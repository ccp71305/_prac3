package com.inttra.mercury.oceanschedules.process.osInitialLoad;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Charsets;
import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantQuery;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.Identifier;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.config.OceanSchedulesInitialLoadConfig;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.models.OSRecordFieldIndex;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.models.PortPairScheduleInitialLoad;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.util.ActionType;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.util.CanonicalPortType;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.util.EdifactPortType;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.SparkContext;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.Function;
import org.apache.spark.api.java.function.MapPartitionsFunction;
import org.apache.spark.broadcast.Broadcast;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.StructField;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.*;

import static org.apache.spark.sql.functions.col;

@Slf4j
public class OceanSchedulesInitialLoadProcess implements Serializable {
    private SparkConf sparkConf;
    private OceanSchedulesInitialLoadConfig oceanSchedulesInitialLoadConfig;
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;
    private GeographyService geographyService;
    private S3WorkspaceService s3WorkspaceService;
    private final static Map<String, NetworkParticipant> networkParticipantByCarrierId = new HashMap<>();
    private final static Map<String, Integer> unLocCodeToLocationIdMap = new HashMap<>();
    private final static String CARRIER_VO = "Carrier_VO";
    private final static String CARRIER_ID = "carrierId";
    private final static String SCAC_CODE = "scacCode";
    private final static String S3Prefix = "s3://";
    private final static String FILE_DELIMITER = ";";

    @Inject
    public OceanSchedulesInitialLoadProcess(OceanSchedulesInitialLoadConfig oceanSchedulesInitialLoadConfig,
                                            NetworkParticipantServiceImpl networkParticipantServiceImpl,
                                            GeographyService geographyService,
                                            S3WorkspaceService s3WorkspaceService) {
        this.oceanSchedulesInitialLoadConfig = oceanSchedulesInitialLoadConfig;
        this.networkParticipantServiceImpl = networkParticipantServiceImpl;
        this.geographyService = geographyService;
        this.s3WorkspaceService = s3WorkspaceService;

        sparkConf = new SparkConf().setAppName("OsInitialLoad").setMaster("yarn");
        sparkConf.set("spark.executor.instances", oceanSchedulesInitialLoadConfig.getSparkConfig().getExecutorInstances());
        sparkConf.set("spark.executor.cores", oceanSchedulesInitialLoadConfig.getSparkConfig().getExecutorCores());
        sparkConf.set("spark.executor.memory", oceanSchedulesInitialLoadConfig.getSparkConfig().getExecutorMemory());
        sparkConf.set("spark.driver.memory", oceanSchedulesInitialLoadConfig.getSparkConfig().getDriverMemory());
        sparkConf.set("spark.driver.maxResultSize", oceanSchedulesInitialLoadConfig.getSparkConfig().getDriverMaxResultSize());
        sparkConf.set("spark.dynamicAllocation.enabled", oceanSchedulesInitialLoadConfig.getSparkConfig().getDynamicAllocation());
        sparkConf.set("spark.sql.autoBroadcastJoinThreshold", oceanSchedulesInitialLoadConfig.getSparkConfig().getAutoBroadcastJoinThreshold());
        sparkConf.set("spark.network.timeout", oceanSchedulesInitialLoadConfig.getSparkConfig().getNetworkTimeout());
        sparkConf.set("spark.executor.heartbeatInterval", oceanSchedulesInitialLoadConfig.getSparkConfig().getHeartbeatInterval());

    }

    public void loadOsData() {

        String fileName = oceanSchedulesInitialLoadConfig.getS3Config().getS3Bucket() + "/" + oceanSchedulesInitialLoadConfig.getS3Config().getS3File();
        JavaSparkContext jsc = JavaSparkContext.fromSparkContext(SparkContext.getOrCreate(sparkConf));
        SparkSession spark = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate();
        log.info("Process Started");

        loadNetworkParticipants();


        Dataset<Row> oceanSchedulesData = spark.read().option("delimiter", FILE_DELIMITER).csv(S3Prefix + fileName);
        oceanSchedulesData.persist();
        oceanSchedulesData.show(1);
        log.info("OceanSchedules File Read");

        List<String> carrierIdList = oceanSchedulesData.select(col("_c" + OSRecordFieldIndex.CARRIER_ID.getIndex())).distinct().as(Encoders.STRING()).collectAsList();
        log.info("Unique Carrier List Generated: " + carrierIdList.size());

        Set<String> finalUnLocCodeList = getUnLocCodeList(oceanSchedulesData);
        resolveGeographyList(finalUnLocCodeList);
        log.info("Unique UnLocCode List Generated: " + finalUnLocCodeList.size());

        Broadcast<Map<String, NetworkParticipant>> networkParticipantBroadcast = jsc.broadcast(networkParticipantByCarrierId);
        Broadcast<Map<String, Integer>> geographyBroadcast = jsc.broadcast(unLocCodeToLocationIdMap);

        Function fileToPortPairSchedule = (Function<Row, SparkPortPairSchedule>) row -> {
            SparkPortPairSchedule sparkPortPairSchedule = new SparkPortPairSchedule();
            sparkPortPairSchedule.setInterchangeTimestamp(row.getAs(OSRecordFieldIndex.LAST_UPDATED.getIndex()));
            sparkPortPairSchedule.setActionType(ActionType.ORIGINAL.getAttribute());
            sparkPortPairSchedule.setDocumentTimestamp(row.getAs(OSRecordFieldIndex.LAST_UPDATED.getIndex()));
            sparkPortPairSchedule.setCarrierId(Integer.parseInt(row.getAs(OSRecordFieldIndex.CARRIER_ID.getIndex())));
            String key = row.getAs(OSRecordFieldIndex.CARRIER_ID.getIndex()).toString();
            sparkPortPairSchedule.setScacCode(resolveScacCode(key, networkParticipantBroadcast));
            sparkPortPairSchedule.setNetworkParticipantId(resolveNetworkParticipantId(key, networkParticipantBroadcast));
            sparkPortPairSchedule.setConveyanceReferenceNumber(row.getAs(OSRecordFieldIndex.CONVEYANCE_REFERENCE_NUMBER.getIndex()));
            sparkPortPairSchedule.setLloydsNumber(row.getAs(OSRecordFieldIndex.LLOYDS_NUMBER.getIndex()));
            sparkPortPairSchedule.setVesselName(row.getAs(OSRecordFieldIndex.VESSEL_NAME.getIndex()));
            sparkPortPairSchedule.setVoyageNumber(row.getAs(OSRecordFieldIndex.VOYAGE_NUMBER.getIndex()));
            sparkPortPairSchedule.setServiceName(row.getAs(OSRecordFieldIndex.SERVICE_NAME.getIndex()));
            String loadPortType = row.getAs(OSRecordFieldIndex.LOAD_ACTION_ID.getIndex());
            String destinationPortType = row.getAs(OSRecordFieldIndex.DESTINATION_ACTION_ID.getIndex());
            sparkPortPairSchedule.setLoadPortType(resolveLoadPortType(loadPortType));
            sparkPortPairSchedule.setDestinationPortType(resolveDestinationPortType(destinationPortType));
            sparkPortPairSchedule.setLoadPortUnLocCode(row.getAs(OSRecordFieldIndex.LOAD_PORT_UN_CODE.getIndex()));
            String loadPortUnLocCode = row.getAs(OSRecordFieldIndex.LOAD_PORT_UN_CODE.getIndex());
            sparkPortPairSchedule.setLoadPortLocationId(resolveLoadPortLocationId(loadPortUnLocCode, geographyBroadcast));
            sparkPortPairSchedule.setLoadPortDepartureDate(row.getAs(OSRecordFieldIndex.LOAD_DEPARTURE_DATE.getIndex()));
            sparkPortPairSchedule.setLoadPortActualDepartureIndicator(!(row.getString(OSRecordFieldIndex.LOAD_DEPARTURE_ACTUAL.getIndex()).equals("0")));
            sparkPortPairSchedule.setLoadPortActualArrivalIndicator(false);
            sparkPortPairSchedule.setDestinationPortUnLocCode(row.getAs(OSRecordFieldIndex.DESTINATION_PORT_UN_CODE.getIndex()));
            String destinationPortUnLocCode = row.getAs(OSRecordFieldIndex.DESTINATION_PORT_UN_CODE.getIndex());
            sparkPortPairSchedule.setDestinationPortLocationId(resolveDestinationPortLocationId(destinationPortUnLocCode, geographyBroadcast));
            sparkPortPairSchedule.setDestinationPortArrivalDate(row.getAs(OSRecordFieldIndex.DESTINATION_ARRIVAL_DATE.getIndex()));
            sparkPortPairSchedule.setDestinationPortActualArrivalIndicator(!(row.getString(OSRecordFieldIndex.DESTINATION_ARRIVAL_ACTUAL.getIndex()).equals("0")));
            sparkPortPairSchedule.setDestinationPortActualDepartureIndicator(false);
            resolveScheduleId(sparkPortPairSchedule);
            return sparkPortPairSchedule;
        };

        JavaRDD<Row> javaRDD = oceanSchedulesData.javaRDD();
        log.info("Starting Map");
        JavaRDD<SparkPortPairSchedule> portPairScheduleJavaRDD = javaRDD.map(fileToPortPairSchedule);
        log.info("Port Pair Schedule Java RDD Created");

        Dataset<Row> finalPortPairSchedule = spark.createDataFrame(portPairScheduleJavaRDD, SparkPortPairSchedule.class);
        Dataset<Row> modifiedPortPairSchedule = finalPortPairSchedule.na().fill("");
        modifiedPortPairSchedule.persist();
        modifiedPortPairSchedule.show(1);
        log.info("Port Pair Schedule DataFrame Created");

        for (String carrier : carrierIdList) {
            log.info("Carrier ID: " + carrier);
            if (networkParticipantByCarrierId.get(carrier) != null) {
                networkParticipantByCarrierId.get(carrier).getIdentifier().stream()
                        .filter((Identifier identifier) -> identifier.getType().equalsIgnoreCase(SCAC_CODE))
                        .findFirst().ifPresent((identifier) -> {
                    String scacCode = identifier.getValue();
                    log.info("Scac Code " + scacCode);
                    String outputBucketName = oceanSchedulesInitialLoadConfig.getS3Config().getS3OutputBucket();
                    String outputFileName = oceanSchedulesInitialLoadConfig.getS3Config().getS3OutputPath() + "/" + scacCode + "/" + LocalDate.now() + "/";
                    String s3Path = S3Prefix + outputBucketName + "/" + outputFileName;
                    log.info("S3 Path: " + s3Path);
                    Dataset<Row> portPairByCarrierId = modifiedPortPairSchedule.filter("carrierId = " + carrier);
                    portPairByCarrierId.show(1);
                    //Dataset stringPortPairByCarrierId = portPairByCarrierId.mapPartitions(mapPartitionToPortPairSchedule, Encoders.STRING());
                    Dataset<Row> repartitionedPortPairByCarrierId = portPairByCarrierId.repartition(10);
                    repartitionedPortPairByCarrierId.write().format("json").save(s3Path);
                    log.info("File Written for carrier: " + carrier);
                    s3WorkspaceService.deleteObject(outputBucketName, outputFileName + "_SUCCESS");
                });
            }
        }
    }

    private void loadNetworkParticipants() {
        log.info("Loading Network Participants");
        NetworkParticipantQuery query = NetworkParticipantQuery.builder().networkFunctionCode(CARRIER_VO).build();
        List<NetworkParticipant> networkParticipantList = networkParticipantServiceImpl.getNetworkParticipants(query);
        networkParticipantList.forEach((NetworkParticipant networkParticipant) -> {
            networkParticipant.getIdentifier().forEach((Identifier identifier) -> {
                if (identifier.getType().equalsIgnoreCase(CARRIER_ID)) {
                    networkParticipantByCarrierId.put(identifier.getValue(), networkParticipant);
                }
            });
        });
        log.info("Network Participant Map Created");
    }

    private static String resolveScacCode(String key, Broadcast<Map<String, NetworkParticipant>> networkParticipantBroadcast) {
        if (networkParticipantBroadcast.value().containsKey(key)) {
            return networkParticipantBroadcast.value().get(key).getIdentifier().stream()
                    .filter((Identifier identifier) -> identifier.getType().equalsIgnoreCase(SCAC_CODE))
                    .map(identifier -> identifier.getValue())
                    .findFirst().orElse(null);
        }
        return null;
    }

    private static Integer resolveNetworkParticipantId(String key, Broadcast<Map<String, NetworkParticipant>> networkParticipantBroadcast) {
        if (networkParticipantBroadcast.value().containsKey(key)) {
            return networkParticipantBroadcast.value().get(key).getId();
        }
        return null;
    }


    private static String resolveLoadPortType(String loadPortType) {
        if (loadPortType.equalsIgnoreCase(EdifactPortType.PORT_OF_LOADING.getAttribute())) {
            return CanonicalPortType.PORT_OF_LOAD.getAttribute();
        }
        if (loadPortType.equalsIgnoreCase(EdifactPortType.PLACE_OF_RECEIPT.getAttribute())) {
            return CanonicalPortType.PLACE_OF_RECEIPT.getAttribute();
        }
        return null;
    }

    private static String resolveDestinationPortType(String destinationPortType) {
        if (destinationPortType.equalsIgnoreCase(EdifactPortType.PORT_OF_DISCHARGE.getAttribute())) {
            return CanonicalPortType.PORT_OF_DISCHARGE.getAttribute();
        }
        if (destinationPortType.equalsIgnoreCase(EdifactPortType.PLACE_OF_DELIVERY.getAttribute())) {
            return CanonicalPortType.PLACE_OF_DELIVERY.getAttribute();
        }
        return null;
    }

    private static Integer resolveLoadPortLocationId(String loadPortUnLocCode, Broadcast<Map<String, Integer>> geographyBroadcast) {
        if (geographyBroadcast.value().containsKey(loadPortUnLocCode)) {
            return geographyBroadcast.value().get(loadPortUnLocCode);
        }
        return null;

    }

    private static Integer resolveDestinationPortLocationId(String destinationPortUnLocCode, Broadcast<Map<String, Integer>> geographyBroadcast) {
        if (geographyBroadcast.value().containsKey(destinationPortUnLocCode)) {
            return geographyBroadcast.value().get(destinationPortUnLocCode);
        }
        return null;

    }


    private void resolveGeographyList(Set<String> unLocCodeSet) {
        List<String> unLocCodeList = new ArrayList<>(unLocCodeSet);
        unLocCodeList.forEach(unLocCode -> {
            Optional<Geography> geographyOptional = geographyService.getByLocationCode(unLocCode);
            geographyOptional.ifPresent((Geography geography) -> {
                unLocCodeToLocationIdMap.put(geography.getUnLocode(), geography.getLocationId());
            });
        });
    }

    private Set<String> getUnLocCodeList(Dataset<Row> oceanSchedulesData) {
        List<String> unLocCodeList = new ArrayList<>();
        unLocCodeList.addAll(oceanSchedulesData.select(col("_c" + OSRecordFieldIndex.LOAD_PORT_UN_CODE.getIndex())).distinct().as(Encoders.STRING()).collectAsList());
        unLocCodeList.addAll(oceanSchedulesData.select(col("_c" + OSRecordFieldIndex.DESTINATION_PORT_UN_CODE.getIndex())).distinct().as(Encoders.STRING()).collectAsList());
        return new HashSet<>(unLocCodeList);
    }

    private static void resolveScheduleId(SparkPortPairSchedule sparkPortPairSchedule) {
        String hashString = sparkPortPairSchedule.getCarrierId() + sparkPortPairSchedule.getVesselName() +
                sparkPortPairSchedule.getVoyageNumber() + sparkPortPairSchedule.getLoadPortLocationId() +
                sparkPortPairSchedule.getDestinationPortLocationId();
        HashCode md5 = Hashing.md5().hashString(hashString, Charsets.UTF_8);
        sparkPortPairSchedule.setShortenedScheduleId(md5.asLong() >>> 1);
        sparkPortPairSchedule.setHashString(md5.toString());
    }

}

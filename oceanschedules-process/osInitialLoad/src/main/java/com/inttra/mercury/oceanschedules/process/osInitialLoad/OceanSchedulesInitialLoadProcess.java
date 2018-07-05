package com.inttra.mercury.oceanschedules.process.osInitialLoad;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantQuery;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.Identifier;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.config.OceanSchedulesInitialLoadConfig;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.models.OSRecordFieldIndex;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.util.ActionType;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.util.CanonicalPortType;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.util.EdifactPortType;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.SparkContext;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.apache.spark.sql.functions.col;

@Slf4j
public class OceanSchedulesInitialLoadProcess implements Serializable {
    private SparkConf sparkConf;
    private OceanSchedulesInitialLoadConfig oceanSchedulesInitialLoadConfig;
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;
    private GeographyService geographyService;
    private final static String CARRIER_VO = "Carrier_VO";
    private final static String CARRIER_ID = "carrierId";
    private final static String SCAC_CODE = "scacCode";

    @Inject
    public OceanSchedulesInitialLoadProcess(OceanSchedulesInitialLoadConfig oceanSchedulesInitialLoadConfig,
                                            NetworkParticipantServiceImpl networkParticipantServiceImpl,
                                            GeographyService geographyService) {
        this.oceanSchedulesInitialLoadConfig = oceanSchedulesInitialLoadConfig;
        this.networkParticipantServiceImpl = networkParticipantServiceImpl;
        this.geographyService = geographyService;

        sparkConf = new SparkConf().setAppName("OsInitialLoad").setMaster("yarn");
        sparkConf.set("spark.executor.instances", oceanSchedulesInitialLoadConfig.getSparkConfig().getExecutorInstances());
        sparkConf.set("spark.executor.cores", oceanSchedulesInitialLoadConfig.getSparkConfig().getExecutorCores());
        sparkConf.set("spark.executor.memory", oceanSchedulesInitialLoadConfig.getSparkConfig().getExecutorMemory());
        sparkConf.set("spark.driver.memory", oceanSchedulesInitialLoadConfig.getSparkConfig().getDriverMemory());
        sparkConf.set("spark.driver.maxResultSize", oceanSchedulesInitialLoadConfig.getSparkConfig().getDriverMaxResultSize());
        sparkConf.set("spark.sql.autoBroadcastJoinThreshold", oceanSchedulesInitialLoadConfig.getSparkConfig().getAutoBroadcastJoinThreshold());
        sparkConf.set("spark.dynamicAllocation.enabled", oceanSchedulesInitialLoadConfig.getSparkConfig().getDynamicAllocation());
        sparkConf.set("spark.network.timeout", oceanSchedulesInitialLoadConfig.getSparkConfig().getNetworkTimeout());
        sparkConf.set("spark.executor.heartbeatInterval", oceanSchedulesInitialLoadConfig.getSparkConfig().getHeartbeatInterval());
        sparkConf.set("yarn.nodemanager.resource.memory-mb", oceanSchedulesInitialLoadConfig.getSparkConfig().getYarnResourceMemory());
        sparkConf.set("yarn.nodemanager.resource.cpu-vcores", oceanSchedulesInitialLoadConfig.getSparkConfig().getYarnResourceCores());
        sparkConf.set("yarn.nodemanager.vmem-check-enabled", oceanSchedulesInitialLoadConfig.getSparkConfig().getYarnVmemCheck());
    }

    public void loadOsData() {

        Map<String, NetworkParticipant> networkParticipantByCarrierId = loadNetworkParticipants();
        String fileName = oceanSchedulesInitialLoadConfig.getS3Config().getS3Bucket() + "/" + oceanSchedulesInitialLoadConfig.getS3Config().getS3File();
        JavaSparkContext jsc = JavaSparkContext.fromSparkContext(SparkContext.getOrCreate(sparkConf));
        SparkSession spark = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate();
        log.info("Process Started");

        Dataset<Row> oceanSchedulesData = spark.read().option("delimiter", ";").csv(fileName);
        JavaRDD<Row> javaRDD = oceanSchedulesData.javaRDD();
        JavaRDD<PortPairSchedule> portPairScheduleJavaRDD = javaRDD.map(row -> {
            PortPairSchedule portPairSchedule = new PortPairSchedule();
            portPairSchedule.setInterchangeTimestamp(row.getAs(OSRecordFieldIndex.LAST_UPDATED.getIndex()));
            portPairSchedule.setActionType(ActionType.ORIGINAL.getAttribute());
            portPairSchedule.setDocumentTimestamp(row.getAs(OSRecordFieldIndex.LAST_UPDATED.getIndex()));
            portPairSchedule.setCarrierId(row.getAs(OSRecordFieldIndex.CARRIER_ID.getIndex()));
            resolveNetworkParticipant(portPairSchedule, networkParticipantByCarrierId);
            portPairSchedule.setConveyanceReferenceNumber(row.getAs(OSRecordFieldIndex.CONVEYANCE_REFERENCE_NUMBER.getIndex()));
            portPairSchedule.setLloydsNumber(row.getAs(OSRecordFieldIndex.LLOYDS_NUMBER.getIndex()));
            portPairSchedule.setVesselName(row.getAs(OSRecordFieldIndex.VESSEL_NAME.getIndex()));
            portPairSchedule.setVoyageNumber(row.getAs(OSRecordFieldIndex.VOYAGE_NUMBER.getIndex()));
            portPairSchedule.setServiceName(row.getAs(OSRecordFieldIndex.SERVICE_NAME.getIndex()));
            resolvePortType(row, portPairSchedule);
            portPairSchedule.setLoadPortUnLocCode(row.getAs(OSRecordFieldIndex.LOAD_PORT_UN_CODE.getIndex()));
            resolveLoadPortLocationId(portPairSchedule);
            portPairSchedule.setLoadPortDepartureDate(row.getAs(OSRecordFieldIndex.LOAD_DEPARTURE_DATE.getIndex()));
            portPairSchedule.setLoadPortActualDepartureIndicator(!(row.getAs(OSRecordFieldIndex.LOAD_DEPARTURE_ACTUAL.getIndex()).equals(0)));
            portPairSchedule.setLoadPortArrivalDate(row.getAs(OSRecordFieldIndex.LOAD_ARRIVAL_DATE.getIndex()));
            portPairSchedule.setLoadPortActualArrivalIndicator(!(row.getAs(OSRecordFieldIndex.LOAD_ARRIVAL_ACTUAL.getIndex()).equals(0)));
            portPairSchedule.setDestinationPortUnLocCode(row.getAs(OSRecordFieldIndex.DESTINATION_PORT_UN_CODE.getIndex()));
            resolveDestinationPortLocationId(portPairSchedule);
            portPairSchedule.setDestinationPortDepartureDate(row.getAs(OSRecordFieldIndex.DESTINATION_DEPARTURE_DATE.getIndex()));
            portPairSchedule.setDestinationPortActualDepartureIndicator(!(row.getAs(OSRecordFieldIndex.DESTINATION_DEPARTURE_ACTUAL.getIndex()).equals(0)));
            portPairSchedule.setDestinationPortArrivalDate(row.getAs(OSRecordFieldIndex.DESTINATION_ARRIVAL_DATE.getIndex()));
            portPairSchedule.setDestinationPortActualArrivalIndicator(!(row.getAs(OSRecordFieldIndex.DESTINATION_ARRIVAL_ACTUAL.getIndex()).equals(0)));
            return portPairSchedule;
        });
    }

    private Map<String, NetworkParticipant> loadNetworkParticipants() {
        NetworkParticipantQuery query = NetworkParticipantQuery.builder().networkFunctionCode(CARRIER_VO).build();
        List<NetworkParticipant> networkParticipantList = networkParticipantServiceImpl.getNetworkParticipants(query);
        Map<String, NetworkParticipant> networkParticipantByCarrierId = new HashMap<>();
        networkParticipantList.forEach((NetworkParticipant networkParticipant) -> {
            networkParticipant.getIdentifier().forEach((Identifier identifier) -> {
                if (identifier.getType().equalsIgnoreCase(CARRIER_ID)) {
                    networkParticipantByCarrierId.put(identifier.getValue(), networkParticipant);
                }
            });
        });
        return networkParticipantByCarrierId;
    }

    private void resolveNetworkParticipant(PortPairSchedule portPairSchedule, Map<String, NetworkParticipant> networkParticipantByCarrierId) {
        String key = portPairSchedule.getCarrierId().toString();
        if (networkParticipantByCarrierId.containsKey(key)) {
            NetworkParticipant networkParticipant = networkParticipantByCarrierId.get(key);
            networkParticipant.getIdentifier().forEach((Identifier identifier) -> {
                if (identifier.getType().equalsIgnoreCase(SCAC_CODE)) {
                    portPairSchedule.setScacCode(identifier.getValue());
                }
            });
            portPairSchedule.setNetworkParticipantId(networkParticipant.getId());
        }
    }

    private void resolvePortType(Row row, PortPairSchedule portPairSchedule) {
        String loadPortType = row.getAs(OSRecordFieldIndex.LOAD_ACTION_ID.getIndex());
        String destinationPortType = row.getAs(OSRecordFieldIndex.DESTINATION_ACTION_ID.getIndex());
        if (loadPortType.equalsIgnoreCase(EdifactPortType.PORT_OF_LOADING.getAttribute())) {
            portPairSchedule.setLoadPortType(CanonicalPortType.PORT_OF_LOAD.getAttribute());
        }
        if (loadPortType.equalsIgnoreCase(EdifactPortType.PLACE_OF_RECEIPT.getAttribute())) {
            portPairSchedule.setLoadPortType(CanonicalPortType.PLACE_OF_RECEIPT.getAttribute());
        }
        if (destinationPortType.equalsIgnoreCase(EdifactPortType.PLACE_OF_DELIVERY.getAttribute())) {
            portPairSchedule.setDestinationPortType(CanonicalPortType.PLACE_OF_DELIVERY.getAttribute());
        }
        if (destinationPortType.equalsIgnoreCase(EdifactPortType.PORT_OF_DISCHARGE.getAttribute())) {
            portPairSchedule.setDestinationPortType(CanonicalPortType.PORT_OF_DISCHARGE.getAttribute());
        }
    }

    private void resolveLoadPortLocationId(PortPairSchedule portPairSchedule) {
        String loadPortUnLocCode = portPairSchedule.getLoadPortUnLocCode();
        Optional<Geography> geographyOptional = geographyService.getByLocationCode(loadPortUnLocCode);
        geographyOptional.ifPresent((Geography geography) -> {
            portPairSchedule.setLoadPortLocationId(geography.getLocationId());
        });
    }

    private void resolveDestinationPortLocationId(PortPairSchedule portPairSchedule) {
        String destinationPortUnLocCode = portPairSchedule.getDestinationPortUnLocCode();
        Optional<Geography> geographyOptional = geographyService.getByLocationCode(destinationPortUnLocCode);
        geographyOptional.ifPresent((Geography geography) -> {
            portPairSchedule.setDestinationPortLocationId(geography.getLocationId());
        });
    }

}

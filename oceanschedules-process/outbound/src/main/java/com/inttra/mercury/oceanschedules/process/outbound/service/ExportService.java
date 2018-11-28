package com.inttra.mercury.oceanschedules.process.outbound.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.alias.AliasServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.alias.model.Alias;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.ExportPreferenceValidatorBuilder;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;

import java.io.Serializable;
import java.io.File;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import org.apache.log4j.Level;
import org.apache.log4j.LogManager;
import org.apache.spark.SparkConf;
import org.apache.spark.SparkContext;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.Function;
import org.apache.spark.broadcast.Broadcast;
import org.apache.spark.sql.*;
import org.apache.spark.sql.types.StructType;
import scala.Tuple2;

@Slf4j
public class ExportService implements Serializable {

    private SparkConf sparkConf;
    private OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;
    private final SubscriptionServiceImpl subscriptionServiceImpl;
    private final PreferenceResolver preferenceResolver;
    private final static StructType SPARK_PORT_PAIR_STRUCT = Encoders.bean(DeltaPortPairSchedule.class).schema();
    private final static String BACK_SLASH = "/";
    private final static String STAR = "*";
    private final static String MOST_RECENT_PORT_PAIR = "most_recent_port_pair";
    private final static String S3_Prefix = "s3://";
    private SparkSession spark;
    private JavaSparkContext jsc;
    private JavaRDD<Row> javaRDD;
    private JavaRDD<Row> deltaJavaRDD;
    private final SQSClient sqsClient;
    private final static String TARGET_ID = "targetId";
    private final static String CONTEXT_CODE = "contextCode";
    private final static String PUBLISH_SCHEDULE = "publishSchedule";
    private final static String TARGET_TYPE = "targetType";
    private final static String INTEGRATION_PROFILE_FORMAT = "IntegrationProfileFormat";
    private final static String SCAC = "fileNameToken.scac";
    private final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();
    private final AliasServiceImpl aliasServiceImpl;
    private final NetworkParticipantServiceImpl networkParticipantServiceImpl;
    private final static int SPARK_PORT_PAIR_GROUP = 999;
    private final S3WorkspaceService s3WorkspaceService;
    private final static String KEY_DELIMITER = "_";
    private final static int LLOYDS_CHARACTER_LIMIT = 7;

    @Inject
    public ExportService(OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                         SubscriptionServiceImpl subscriptionServiceImpl,
                         PreferenceResolver preferenceResolver,
                         SQSClient sqsClient,
                         AliasServiceImpl aliasServiceImpl,
                         NetworkParticipantServiceImpl networkParticipantServiceImpl,
                         S3WorkspaceService s3WorkspaceService) {
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
        this.subscriptionServiceImpl = subscriptionServiceImpl;
        this.preferenceResolver = preferenceResolver;
        this.sqsClient = sqsClient;
        this.aliasServiceImpl = aliasServiceImpl;
        this.networkParticipantServiceImpl = networkParticipantServiceImpl;
        this.s3WorkspaceService = s3WorkspaceService;

        sparkConf = new SparkConf().setAppName("OsOutboundProcess").setMaster("yarn");
        sparkConf.set("spark.executor.instances", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorInstances());
        sparkConf.set("spark.executor.cores", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorCores());
        sparkConf.set("spark.executor.memory", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorMemory());
        sparkConf.set("spark.driver.maxResultSize", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDriverMaxResultSize());
        sparkConf.set("spark.dynamicAllocation.enabled", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDynamicAllocation());
        LogManager.getLogger("org").setLevel(Level.ERROR);
        LogManager.getLogger("akka").setLevel(Level.ERROR);
    }

    public void exportCarrierScheduleData(String scac, Set<String> inttraCompanyIds, String processDate, boolean deltaExists) throws Exception {
        if (!Strings.isNullOrEmpty(scac) && !Strings.isNullOrEmpty(processDate)) {
            String outboundProcessingDate = ZonedDateTime.now(ZoneId.of("UTC")).toLocalDate().toString();
            Set<Subscription> subscriptions = findSubscriptions(inttraCompanyIds);
            Set<ScheduleExportSummary> exportSummaries = preferenceResolver.buildScheduleExportSummaries(scac, subscriptions, outboundProcessingDate);
            loadOsData(exportSummaries, scac, processDate, deltaExists, outboundProcessingDate);
            log.info("Process Completed");
        } else {
            throw new IllegalArgumentException("ExportService -> exportCarrierScheduleData -> Missing scac or processDate");
        }
    }

    private void loadOsData(Set<ScheduleExportSummary> scheduleExportSummaries, String scac, String processDate, boolean deltaExists, String outboundProcessingDate) {
        if (scheduleExportSummaries == null || scheduleExportSummaries.isEmpty()) {
            log.info("Missing Schedule Export Summaries to Process Data");
            return;
        }
        jsc = JavaSparkContext.fromSparkContext(SparkContext.getOrCreate(sparkConf));
        spark = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate();
        javaRDD = getJavaRdd(oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket(), oceanSchedulesOutboundProcessorConfiguration.
                getS3Config().getS3InputPath(), scac, processDate);
        log.info("count of total current port pairs - " + javaRDD.count());
        if (deltaExists) {
            deltaJavaRDD = getDeltaJavaRDD(oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket(), oceanSchedulesOutboundProcessorConfiguration.
                    getS3Config().getS3DeltaPath(), scac, processDate);
            log.info("count of total delta port pairs - " + deltaJavaRDD.count());
        }
        scheduleExportSummaries.parallelStream().forEach((ScheduleExportSummary scheduleExportSummary) -> {
            log.info("Processing Company - " + scheduleExportSummary.getLogContext().getInttraCompanyId());
            List<Predicate<DeltaPortPairSchedule>> preferenceValidator = new ExportPreferenceValidatorBuilder(scheduleExportSummary).buildPreferenceValidator();
            String alias = resolveAlias(scheduleExportSummary);
            Broadcast<String> aliasBroadcast = jsc.broadcast(alias);
            Broadcast<List<Predicate<DeltaPortPairSchedule>>> predicateBroadcast = jsc.broadcast(preferenceValidator);
            Function createSparkPortPairSchedule = (Function<Row, DeltaPortPairSchedule> & Serializable) row -> {
                DeltaPortPairSchedule portPair = setSparkPortPairSchedule(row);
                portPair.setValidLloydsCode(checkLloydsCodeValid(portPair));
                Predicate<DeltaPortPairSchedule> finalPredicate = predicateBroadcast.value()
                        .stream().reduce(Predicate::and).orElse(t -> false);
                boolean withinPreferences = finalPredicate.test(portPair);
                if (withinPreferences) {
                    if (!Strings.isNullOrEmpty(aliasBroadcast.value())) {
                        portPair.setScacCode(aliasBroadcast.value());
                    }
                    return portPair;
                } else {
                    return null;
                }
            };
            Boolean delta = scheduleExportSummary.getScheduleExportRequest().getReceiveDeltaSchedules();
            if (delta != null && delta) {
                if (deltaExists) {
                    JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDDFiltered = deltaJavaRDD.map(createSparkPortPairSchedule).filter(Objects::nonNull);
                    JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDD = groupSchedulesByKey(sparkPortPairScheduleJavaRDDFiltered);
                    log.info("count of filtered port pairs - " + sparkPortPairScheduleJavaRDD.count());
                    if (sparkPortPairScheduleJavaRDD.count() != 0) {
                        saveToS3(sparkPortPairScheduleJavaRDD, scheduleExportSummary, outboundProcessingDate);
                    } else {
                        log.info("No filtered port pairs to write");
                    }
                } else {
                    log.error("Delta requested but no delta file found");
                }
            } else {
                JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDDFiltered = javaRDD.map(createSparkPortPairSchedule).filter(Objects::nonNull);
                JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDD = groupSchedulesByKey(sparkPortPairScheduleJavaRDDFiltered);
                log.info("count of filtered port pairs - " + sparkPortPairScheduleJavaRDD.count());
                if (sparkPortPairScheduleJavaRDD.count() != 0) {
                    saveToS3(sparkPortPairScheduleJavaRDD, scheduleExportSummary, outboundProcessingDate);
                } else {
                    log.info("No filtered port pairs to write");
                }
            }
        });
        /*for (ScheduleExportSummary scheduleExportSummary : scheduleExportSummaries) {
            log.info("Processing Company - " + scheduleExportSummary.getLogContext().getInttraCompanyId());
            List<Predicate<DeltaPortPairSchedule>> preferenceValidator = new ExportPreferenceValidatorBuilder(scheduleExportSummary).buildPreferenceValidator();
            String alias = resolveAlias(scheduleExportSummary);
            Broadcast<String> aliasBroadcast = jsc.broadcast(alias);
            Broadcast<List<Predicate<DeltaPortPairSchedule>>> predicateBroadcast = jsc.broadcast(preferenceValidator);
            Function createSparkPortPairSchedule = (Function<Row, DeltaPortPairSchedule> & Serializable) row -> {
                DeltaPortPairSchedule portPair = setSparkPortPairSchedule(row);
                portPair.setValidLloydsCode(checkLloydsCodeValid(portPair));
                Predicate<DeltaPortPairSchedule> finalPredicate = predicateBroadcast.value()
                        .stream().reduce(Predicate::and).orElse(t -> false);
                boolean withinPreferences = finalPredicate.test(portPair);
                if (withinPreferences) {
                    if (!Strings.isNullOrEmpty(aliasBroadcast.value())) {
                        portPair.setScacCode(aliasBroadcast.value());
                    }
                    return portPair;
                } else {
                    return null;
                }
            };
            Boolean delta = scheduleExportSummary.getScheduleExportRequest().getReceiveDeltaSchedules();
            if (delta != null && delta) {
                if (deltaExists) {
                    JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDDFiltered = deltaJavaRDD.map(createSparkPortPairSchedule).filter(Objects::nonNull);
                    JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDD = groupSchedulesByKey(sparkPortPairScheduleJavaRDDFiltered);
                    log.info("count of filtered port pairs - " + sparkPortPairScheduleJavaRDD.count());
                    if (sparkPortPairScheduleJavaRDD.count() != 0) {
                        saveToS3(sparkPortPairScheduleJavaRDD, scheduleExportSummary, outboundProcessingDate);
                    } else {
                        log.info("No filtered port pairs to write");
                    }
                } else {
                    log.error("Delta requested but no delta file found");
                }
            } else {
                JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDDFiltered = javaRDD.map(createSparkPortPairSchedule).filter(Objects::nonNull);
                JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDD = groupSchedulesByKey(sparkPortPairScheduleJavaRDDFiltered);
                log.info("count of filtered port pairs - " + sparkPortPairScheduleJavaRDD.count());
                if (sparkPortPairScheduleJavaRDD.count() != 0) {
                    saveToS3(sparkPortPairScheduleJavaRDD, scheduleExportSummary, outboundProcessingDate);
                } else {
                    log.info("No filtered port pairs to write");
                }
            }
        }*/
    }

    private Set<Subscription> findSubscriptions(Set<String> inttraCompanyIds) {
        Set<Subscription> subscriptions;
        if (inttraCompanyIds == null || inttraCompanyIds.isEmpty()) {
            subscriptions = subscriptionServiceImpl.getAllSubscriptions()
                    .stream()
                    .filter(subscription -> subscription.getActiveFlag())
                    .collect(Collectors.toSet());
        } else {
            subscriptions = inttraCompanyIds.stream()
                    .map((String inttraCompanyId) -> {
                        return subscriptionServiceImpl.getIndividualSubscription(inttraCompanyId.trim());
                    })
                    .filter(Objects::nonNull)
                    .flatMap((Set<Subscription> subscriptionSets) -> subscriptionSets.stream())
                    .filter(subscription -> subscription.getActiveFlag())
                    .collect(Collectors.toSet());
        }
        if (subscriptions == null || subscriptions.isEmpty()) {
            log.info("Subscriptions List is Empty");
        }
        return subscriptions;
    }

    private static DeltaPortPairSchedule setSparkPortPairSchedule(Row row) {
        DeltaPortPairSchedule sparkPortPairSchedule = new DeltaPortPairSchedule();
        sparkPortPairSchedule.setShortenedScheduleId(row.getAs("shortenedScheduleId"));
        sparkPortPairSchedule.setHashString(row.getAs("hashString"));
        sparkPortPairSchedule.setInterchangeTimestamp(row.getAs("interchangeTimestamp"));
        sparkPortPairSchedule.setActionType(row.getAs("actionType"));
        sparkPortPairSchedule.setDocumentTimestamp(row.getAs("documentTimestamp"));
        sparkPortPairSchedule.setScacCode(row.getAs("scacCode"));
        sparkPortPairSchedule.setNetworkParticipantId(row.getAs("networkParticipantId"));
        sparkPortPairSchedule.setCarrierId(row.getAs("carrierId"));
        sparkPortPairSchedule.setCompanyName(row.getAs("companyName"));
        sparkPortPairSchedule.setConveyanceReferenceNumber(row.getAs("conveyanceReferenceNumber"));
        sparkPortPairSchedule.setVesselOwner(row.getAs("vesselOwner"));
        sparkPortPairSchedule.setLloydsNumber(row.getAs("lloydsNumber"));
        sparkPortPairSchedule.setVesselName(row.getAs("vesselName"));
        sparkPortPairSchedule.setVoyageNumber(row.getAs("voyageNumber"));
        sparkPortPairSchedule.setAlternateVoyageNumber(row.getAs("alternateVoyageNumber"));
        sparkPortPairSchedule.setServiceName(row.getAs("serviceName"));
        sparkPortPairSchedule.setLoadPortType(row.getAs("loadPortType"));
        sparkPortPairSchedule.setLoadPortUnLocCode(row.getAs("loadPortUnLocCode"));
        sparkPortPairSchedule.setLoadPortLocationId(row.getAs("loadPortLocationId"));
        sparkPortPairSchedule.setLoadPortName(row.getAs("loadPortName"));
        sparkPortPairSchedule.setLoadPortDepartureDate(row.getAs("loadPortDepartureDate"));
        sparkPortPairSchedule.setLoadPortActualDepartureIndicator(row.getAs("loadPortActualDepartureIndicator"));
        sparkPortPairSchedule.setLoadPortArrivalDate(row.getAs("loadPortArrivalDate"));
        sparkPortPairSchedule.setLoadPortActualArrivalIndicator(row.getAs("loadPortActualArrivalIndicator"));
        sparkPortPairSchedule.setDestinationPortType(row.getAs("destinationPortType"));
        sparkPortPairSchedule.setDestinationPortUnLocCode(row.getAs("destinationPortUnLocCode"));
        sparkPortPairSchedule.setDestinationPortLocationId(row.getAs("destinationPortLocationId"));
        sparkPortPairSchedule.setDestinationPortName(row.getAs("destinationPortName"));
        sparkPortPairSchedule.setDestinationPortDepartureDate(row.getAs("destinationPortDepartureDate"));
        sparkPortPairSchedule.setDestinationPortActualDepartureIndicator(row.getAs("destinationPortActualDepartureIndicator"));
        sparkPortPairSchedule.setDestinationPortArrivalDate(row.getAs("destinationPortArrivalDate"));
        sparkPortPairSchedule.setDestinationPortActualArrivalIndicator(row.getAs("destinationPortActualArrivalIndicator"));
        sparkPortPairSchedule.setDeltaFlag(row.getAs("deltaFlag"));
        return sparkPortPairSchedule;
    }

    private void saveToS3(JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDD,
                          ScheduleExportSummary scheduleExportSummary,
                          String outboundProcessingDate) {
        String scac = scheduleExportSummary.getLogContext().getScac();
        String inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
        String outputFileName = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3OutputPath() + BACK_SLASH + outboundProcessingDate + BACK_SLASH +
                inttraCompanyId + BACK_SLASH + scac + BACK_SLASH;
        String bucketName = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3OutputBucket();
        String transformerBucketName = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3TransformerBucket();
        List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList = new ArrayList<>();
        List<List<DeltaPortPairSchedule>> sparkPortPairScheduleList = new ArrayList<>();
        Map<String, List<DeltaPortPairSchedule>> listMap = new HashMap<>();
        Iterator<DeltaPortPairSchedule> iterator = sparkPortPairScheduleJavaRDD.toLocalIterator();
        int count = 0;
        if (scheduleExportSummary.getScheduleExportRequest().getTransactionsPerFile() != null) {
            int transactionsPerFile = scheduleExportSummary.getScheduleExportRequest().getTransactionsPerFile();
            while (iterator.hasNext()) {
                DeltaPortPairSchedule deltaPortPairSchedule = iterator.next();
                String key = deltaPortPairSchedule.getVesselName() + KEY_DELIMITER + deltaPortPairSchedule.getLloydsNumber()
                        + KEY_DELIMITER + deltaPortPairSchedule.getVoyageNumber() + KEY_DELIMITER + deltaPortPairSchedule.getServiceName();
                count = groupScheduleToMap(deltaPortPairSchedule, key, count, listMap);
                if (count == SPARK_PORT_PAIR_GROUP) {
                    addToScheduleGroupList(listMap, sparkPortPairScheduleList, sparkPortPairScheduleGroupList);
                    sparkPortPairScheduleList = new ArrayList<>();
                    listMap = new HashMap<>();
                    count = 0;
                    if (sparkPortPairScheduleGroupList.size() == transactionsPerFile) {
                        writeToS3AndSendSQSMessage(transformerBucketName, sparkPortPairScheduleGroupList, scheduleExportSummary, bucketName, outputFileName);
                        sparkPortPairScheduleGroupList.clear();
                    }
                }
            }
            if (count != 0) {
                addToScheduleGroupList(listMap, sparkPortPairScheduleList, sparkPortPairScheduleGroupList);
                writeToS3AndSendSQSMessage(transformerBucketName, sparkPortPairScheduleGroupList, scheduleExportSummary, bucketName, outputFileName);
            }
        } else {
            while (iterator.hasNext()) {
                DeltaPortPairSchedule deltaPortPairSchedule = iterator.next();
                String key = deltaPortPairSchedule.getVesselName() + KEY_DELIMITER + deltaPortPairSchedule.getLloydsNumber()
                        + KEY_DELIMITER + deltaPortPairSchedule.getVoyageNumber() + KEY_DELIMITER + deltaPortPairSchedule.getServiceName();
                count = groupScheduleToMap(deltaPortPairSchedule, key, count, listMap);
                if (count == SPARK_PORT_PAIR_GROUP) {
                    addToScheduleGroupList(listMap, sparkPortPairScheduleList, sparkPortPairScheduleGroupList);
                    sparkPortPairScheduleList = new ArrayList<>();
                    listMap = new HashMap<>();
                    count = 0;
                }
            }
            if (count != 0) {
                addToScheduleGroupList(listMap, sparkPortPairScheduleList, sparkPortPairScheduleGroupList);
                writeToS3LargeFileAndSendSQSMessage(transformerBucketName, sparkPortPairScheduleGroupList, scheduleExportSummary, bucketName, outputFileName);
            }
        }

    }

    private JavaRDD<Row> getJavaRdd(String bucket, String folder, String scac, String processDate) {
        String fileName = bucket + BACK_SLASH + folder + BACK_SLASH + scac + BACK_SLASH + processDate + BACK_SLASH + MOST_RECENT_PORT_PAIR + BACK_SLASH + STAR;
        Dataset<Row> outboundPortPairs = spark.read().schema(SPARK_PORT_PAIR_STRUCT).json(S3_Prefix + fileName);
        return outboundPortPairs.javaRDD();
    }

    private JavaRDD<Row> getDeltaJavaRDD(String bucket, String folder, String scac, String processDate) {
        String fileName = bucket + BACK_SLASH + folder + BACK_SLASH + scac + BACK_SLASH + processDate + BACK_SLASH + STAR;
        Dataset<Row> outboundPortPairs = spark.read().schema(SPARK_PORT_PAIR_STRUCT).json(S3_Prefix + fileName);
        return outboundPortPairs.javaRDD();
    }

    private void createMetaDataAndSendSQSMessage(ScheduleExportSummary scheduleExportSummary, String transformerOutputFileName) {
        try {
            MetaData metaData = buildMetaData(scheduleExportSummary, transformerOutputFileName);
            String content = OBJECT_MAPPER.writeValueAsString(metaData);
            log.info("Metadata - " + content);
            sqsClient.sendMessage(oceanSchedulesOutboundProcessorConfiguration.getOutQueueUrl(), content);
            log.info("Submitted message to Transformer");
        } catch (Exception ex) {
            log.error("SQS Message Failure due to ", ex);
        }
    }

    private MetaData buildMetaData(ScheduleExportSummary scheduleExportSummary, String transformerOutputFileName) {
        Map<String, String> projections = new HashMap<>();
        projections.put(TARGET_ID, scheduleExportSummary.getIntegrationProfileFormatId());
        projections.put(CONTEXT_CODE, PUBLISH_SCHEDULE);
        projections.put(TARGET_TYPE, INTEGRATION_PROFILE_FORMAT);
        projections.put(SCAC, scheduleExportSummary.getLogContext().getScac());
        String rootWorkflowId = UUID.randomUUID().toString();
        MetaData metaData = new MetaData(
                UUID.randomUUID().toString(),
                rootWorkflowId,
                rootWorkflowId,
                rootWorkflowId,
                oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3TransformerBucket(),
                transformerOutputFileName,
                null,
                projections
        );
        return metaData;
    }

    private String resolveAlias(ScheduleExportSummary scheduleExportSummary) {
        Boolean acceptAlias = scheduleExportSummary.getScheduleExportRequest().getAcceptAlias();
        if (acceptAlias != null && acceptAlias) {
            Integer participantId = extractParticipantId(scheduleExportSummary.getLogContext().getScac());
            Integer ownerId = extractOwnerId(scheduleExportSummary.getLogContext().getInttraCompanyId());
            if (participantId != null && ownerId != null) {
                Optional<Alias> aliasOptional = aliasServiceImpl.findAlias(participantId, ownerId);
                if (aliasOptional.isPresent()) {
                    Alias alias = aliasOptional.get();
                    return alias.getAlias();
                }
            }
            log.info("Alias requested but cannot be resolved");
        }
        return null;
    }

    private Integer extractParticipantId(String scac) {
        Optional<NetworkParticipant> networkParticipantScacOptional = networkParticipantServiceImpl.getByScacCode(scac);
        if (networkParticipantScacOptional.isPresent()) {
            return networkParticipantScacOptional.get().getId();
        }
        log.info("No Network Participant found for given scac");
        return null;
    }

    private Integer extractOwnerId(String inttraCompanyId) {
        Optional<NetworkParticipant> networkParticipantInttraCompanyIdOptional = networkParticipantServiceImpl.getByInttraCompanyId(inttraCompanyId);
        if (networkParticipantInttraCompanyIdOptional.isPresent()) {
            return networkParticipantInttraCompanyIdOptional.get().getId();
        }
        log.info("No Network Participant found for given inttra company id");
        return null;
    }

    private void writeToS3(String bucketName, String transformerOutputFileName, List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList) throws Exception {
        log.info("Output File: " + transformerOutputFileName);
        String content = OBJECT_MAPPER.writeValueAsString(sparkPortPairScheduleGroupList);
        s3WorkspaceService.putObject(bucketName, transformerOutputFileName, content);
        log.info("File Written to Transformer");
    }

    private void writeToS3LargeFile(String bucketName, String fileName, List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList) throws Exception {
        log.info("Output File: " + fileName);
        OBJECT_MAPPER.writeValue(new File("/tmp/test.txt"), sparkPortPairScheduleGroupList);
        log.info("File Written to local directory");
        File file = new File("/tmp/test.txt");
        s3WorkspaceService.multiPartUpload(bucketName, fileName, file);
        log.info("File Written");
        if (file.delete()) {
            log.info("File successully deleted");
        } else {
            log.info("File delete failed");
        }
    }


    private void writeToS3AndSendSQSMessage(String transformerBucketName,
                                            List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList,
                                            ScheduleExportSummary scheduleExportSummary,
                                            String targetBucket,
                                            String targetFileName) {
        try {
            String transformerOutputFileName = UUID.randomUUID().toString() + BACK_SLASH + UUID.randomUUID().toString() + ".json";
            writeToS3(transformerBucketName, transformerOutputFileName, sparkPortPairScheduleGroupList);
            createMetaDataAndSendSQSMessage(scheduleExportSummary, transformerOutputFileName);
            copyToS3(transformerBucketName, transformerOutputFileName, targetBucket, targetFileName);
        } catch (Exception ex) {
            log.error("Exception due to ", ex);
        }
    }

    private void writeToS3LargeFileAndSendSQSMessage(String transformerBucketName,
                                                     List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList,
                                                     ScheduleExportSummary scheduleExportSummary,
                                                     String targetBucket,
                                                     String targetFileName) {
        try {
            String transformerOutputFileName = UUID.randomUUID().toString() + BACK_SLASH + UUID.randomUUID().toString() + ".json";
            writeToS3LargeFile(transformerBucketName, transformerOutputFileName, sparkPortPairScheduleGroupList);
            createMetaDataAndSendSQSMessage(scheduleExportSummary, transformerOutputFileName);
            writeToS3LargeFile(targetBucket, targetFileName + UUID.randomUUID().toString() + ".json", sparkPortPairScheduleGroupList);
        } catch (Exception ex) {
            log.error("Exception due to ", ex);
        }
    }

    private void copyToS3(String sourceBucket,
                          String sourceFileName,
                          String targetBucket,
                          String targetFileName) {
        String outputFileName = targetFileName + UUID.randomUUID().toString() + ".json";
        s3WorkspaceService.copyObject(sourceBucket, sourceFileName, targetBucket, outputFileName);
        log.info("File Written to Outbound");
    }

    private int groupScheduleToMap(DeltaPortPairSchedule deltaPortPairSchedule,
                                   String key,
                                   int count,
                                   Map<String, List<DeltaPortPairSchedule>> listMap) {
        if (listMap.containsKey(key)) {
            List<DeltaPortPairSchedule> deltaPortPairScheduleList = listMap.get(key);
            deltaPortPairScheduleList.add(deltaPortPairSchedule);
            listMap.put(key, deltaPortPairScheduleList);
        } else {
            listMap.put(key, Lists.newArrayList(deltaPortPairSchedule));
        }
        count++;
        return count;
    }

    private void addToScheduleGroupList(Map<String, List<DeltaPortPairSchedule>> listMap,
                                        List<List<DeltaPortPairSchedule>> sparkPortPairScheduleList,
                                        List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList) {
        Set<String> keys = listMap.keySet();
        for (String uniqueKey : keys) {
            sparkPortPairScheduleList.add(listMap.get(uniqueKey));
        }
        sparkPortPairScheduleGroupList.add(sparkPortPairScheduleList);
    }

    private JavaRDD<DeltaPortPairSchedule> groupSchedulesByKey(JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDD) {
        return sparkPortPairScheduleJavaRDD.mapToPair(deltaPortPairSchedule -> {
            String key = deltaPortPairSchedule.getVesselName() + KEY_DELIMITER + deltaPortPairSchedule.getLloydsNumber()
                    + KEY_DELIMITER + deltaPortPairSchedule.getVoyageNumber() + KEY_DELIMITER + deltaPortPairSchedule.getServiceName();
            return new Tuple2<>(key, deltaPortPairSchedule);
        }).groupByKey().mapPartitions(row -> {
            List<DeltaPortPairSchedule> deltaPortPairScheduleList = new ArrayList<>();
            while (row.hasNext()) {
                deltaPortPairScheduleList.addAll(Lists.newArrayList(row.next()._2));
            }
            Collections.sort(deltaPortPairScheduleList, Comparator.comparing(DeltaPortPairSchedule::getVesselName));
            return deltaPortPairScheduleList.iterator();
        });
    }

    private static Boolean checkLloydsCodeValid(DeltaPortPairSchedule deltaPortPairSchedule) {
        String lloydsCode = deltaPortPairSchedule.getLloydsNumber();
        if (!Strings.isNullOrEmpty(lloydsCode) && lloydsCode.length() == LLOYDS_CHARACTER_LIMIT) {
            int sum = 0;
            char[] chars = lloydsCode.toCharArray();
            int size = chars.length;
            for (int i = size, j = 0; i > 1; i--, j++) {
                sum += Character.getNumericValue(chars[j]) * i;
            }
            int lastDigit = sum % 10;
            if (lastDigit == Character.getNumericValue(chars[size - 1])) {
                return true;
            }
        }
        return false;
    }
}

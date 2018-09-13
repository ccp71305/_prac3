package com.inttra.mercury.oceanschedules.process.outbound.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.networkservices.alias.AliasServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.alias.model.Alias;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.preference.ExportPreferenceValidatorBuilder;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;

import java.io.Serializable;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.SparkContext;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.Function;
import org.apache.spark.broadcast.Broadcast;
import org.apache.spark.sql.*;
import org.apache.spark.sql.types.StructType;

@Slf4j
public class ExportService implements Serializable {

    private SparkConf sparkConf;
    private OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;
    private final SubscriptionServiceImpl subscriptionServiceImpl;
    private final PreferenceResolver preferenceResolver;
    private final static StructType SPARK_PORT_PAIR_STRUCT = Encoders.bean(SparkPortPairSchedule.class).schema();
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
    private final static String SCAC = "scac";
    private final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();
    private final static String PART_00000 = "part-00000";
    private final AliasServiceImpl aliasServiceImpl;
    private final NetworkParticipantServiceImpl networkParticipantServiceImpl;

    @Inject
    public ExportService(OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                         SubscriptionServiceImpl subscriptionServiceImpl,
                         PreferenceResolver preferenceResolver,
                         SQSClient sqsClient,
                         AliasServiceImpl aliasServiceImpl,
                         NetworkParticipantServiceImpl networkParticipantServiceImpl) {
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
        this.subscriptionServiceImpl = subscriptionServiceImpl;
        this.preferenceResolver = preferenceResolver;
        this.sqsClient = sqsClient;
        this.aliasServiceImpl = aliasServiceImpl;
        this.networkParticipantServiceImpl = networkParticipantServiceImpl;

        sparkConf = new SparkConf().setAppName("OsOutboundProcess").setMaster("yarn");
        sparkConf.set("spark.executor.instances", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorInstances());
        sparkConf.set("spark.executor.cores", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorCores());
        sparkConf.set("spark.executor.memory", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorMemory());
        sparkConf.set("spark.driver.memory", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDriverMemory());
        sparkConf.set("spark.driver.maxResultSize", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDriverMaxResultSize());
        sparkConf.set("spark.dynamicAllocation.enabled", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDynamicAllocation());
    }

    public void exportCarrierScheduleData(String scac, Set<String> inttraCompanyIds, String processDate, boolean deltaExists) {
        if (scac != null && processDate != null) {
            Set<Subscription> subscriptions = findSubscriptions(inttraCompanyIds);
            Set<ScheduleExportSummary> exportSummaries = preferenceResolver.buildScheduleExportSummaries(scac, subscriptions, processDate);
            loadOsData(exportSummaries, scac, processDate, deltaExists);
            log.info("Process Completed");
        } else {
            throw new IllegalArgumentException("ExportService -> exportCarrierScheduleData -> Missing scac or processDate");
        }
    }

    private void loadOsData(Set<ScheduleExportSummary> scheduleExportSummaries, String scac, String processDate, boolean deltaExists) {
        if (scheduleExportSummaries == null) {
            throw new IllegalArgumentException("ExportService -> loadOsData -> Missing data to process os export");
        }
        jsc = JavaSparkContext.fromSparkContext(SparkContext.getOrCreate(sparkConf));
        spark = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate();
        javaRDD = getJavaRdd(oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket(), oceanSchedulesOutboundProcessorConfiguration.
                getS3Config().getS3InputPath(), scac, processDate);
        log.info("count of total current port pairs - " + javaRDD.count());
        if (deltaExists) {
            deltaJavaRDD = getJavaRdd(oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket(), oceanSchedulesOutboundProcessorConfiguration.
                    getS3Config().getS3DeltaPath(), scac, processDate);
            log.info("count of total delta port pairs - " + deltaJavaRDD.count());
        }
        for (ScheduleExportSummary scheduleExportSummary : scheduleExportSummaries) {
            log.info("Processing Company - " + scheduleExportSummary.getLogContext().getInttraCompanyId());
            List<Predicate<SparkPortPairSchedule>> preferenceValidator = new ExportPreferenceValidatorBuilder(scheduleExportSummary).buildPreferenceValidator();
            String alias = resolveAlias(scheduleExportSummary);
            Broadcast<String> aliasBroadcast = jsc.broadcast(alias);
            Broadcast<List<Predicate<SparkPortPairSchedule>>> predicateBroadcast = jsc.broadcast(preferenceValidator);
            Function createSparkPortPairSchedule = (Function<Row, SparkPortPairSchedule> & Serializable) row -> {
                SparkPortPairSchedule portPair = setSparkPortPairSchedule(row);
                Predicate<SparkPortPairSchedule> finalPredicate = predicateBroadcast.value()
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
                    JavaRDD<SparkPortPairSchedule> sparkPortPairScheduleJavaRDD = deltaJavaRDD.map(createSparkPortPairSchedule).filter(Objects::nonNull);
                    log.info("count of filtered port pairs - " + sparkPortPairScheduleJavaRDD.count());
                    saveToS3(sparkPortPairScheduleJavaRDD, scheduleExportSummary, processDate);
                } else {
                    log.error("Delta requested but no delta file found");
                }
            } else {
                JavaRDD<SparkPortPairSchedule> sparkPortPairScheduleJavaRDD = javaRDD.map(createSparkPortPairSchedule).filter(Objects::nonNull);
                log.info("count of filtered port pairs - " + sparkPortPairScheduleJavaRDD.count());
                saveToS3(sparkPortPairScheduleJavaRDD, scheduleExportSummary, processDate);
            }
        }
    }

    private Set<Subscription> findSubscriptions(Set<String> inttraCompanyIds) {
        Set<Subscription> subscriptions;
        if (inttraCompanyIds == null || inttraCompanyIds.isEmpty()) {
            subscriptions = subscriptionServiceImpl.getAllSubscriptions();
        } else {
            subscriptions = inttraCompanyIds.stream()
                    .map((String inttraCompanyId) -> {
                        return subscriptionServiceImpl.getIndividualSubscription(inttraCompanyId);
                    })
                    .filter(Objects::nonNull)
                    .flatMap((Set<Subscription> subscriptionSets) -> subscriptionSets.stream())
                    .collect(Collectors.toSet());
        }
        return subscriptions;
    }

    private static SparkPortPairSchedule setSparkPortPairSchedule(Row row) {
        SparkPortPairSchedule sparkPortPairSchedule = new SparkPortPairSchedule();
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
        return sparkPortPairSchedule;
    }

    private void saveToS3(JavaRDD<SparkPortPairSchedule> sparkPortPairScheduleJavaRDD,
                          ScheduleExportSummary scheduleExportSummary,
                          String processDate) {
        String scac = scheduleExportSummary.getLogContext().getScac();
        String inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
        String outputFileName = S3_Prefix + oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3OutputBucket() + BACK_SLASH +
                oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3OutputPath() + BACK_SLASH + processDate + BACK_SLASH +
                inttraCompanyId + BACK_SLASH + scac + BACK_SLASH;
        if (scheduleExportSummary.getScheduleExportRequest().getTransactionsPerFile() != null) {
            List<SparkPortPairSchedule> sparkPortPairScheduleList = new ArrayList<>();
            Iterator<SparkPortPairSchedule> iterator = sparkPortPairScheduleJavaRDD.toLocalIterator();
            int transactionsPerFile = scheduleExportSummary.getScheduleExportRequest().getTransactionsPerFile();
            while (iterator.hasNext()) {
                sparkPortPairScheduleList.add(iterator.next());
                if (sparkPortPairScheduleList.size() == transactionsPerFile) {
                    String transformerOutputFileName = getOutputFileName();
                    JavaRDD<SparkPortPairSchedule> finalRdd = jsc.parallelize(sparkPortPairScheduleList);
                    convertToDataFrameAndWriteToS3(finalRdd, outputFileName, transformerOutputFileName);
                    createMetaDataAndSendSQSMessage(scheduleExportSummary, transformerOutputFileName);
                    sparkPortPairScheduleList.clear();
                }
            }
            if (!sparkPortPairScheduleList.isEmpty()) {
                String transformerOutputFileName = getOutputFileName();
                JavaRDD<SparkPortPairSchedule> finalRdd = jsc.parallelize(sparkPortPairScheduleList);
                convertToDataFrameAndWriteToS3(finalRdd, outputFileName, transformerOutputFileName);
                createMetaDataAndSendSQSMessage(scheduleExportSummary, transformerOutputFileName);
            }
        } else {
            String transformerOutputFileName = getOutputFileName();
            convertToDataFrameAndWriteToS3(sparkPortPairScheduleJavaRDD, outputFileName, transformerOutputFileName);
            createMetaDataAndSendSQSMessage(scheduleExportSummary, transformerOutputFileName);
        }

    }

    private void convertToDataFrameAndWriteToS3(JavaRDD<SparkPortPairSchedule> finalRdd,
                                                String outputFileName, String transformerOutputFileName) {
        JavaRDD<String> javaRDD = finalRdd.flatMap(sparkPortPairSchedule -> Arrays.asList(OBJECT_MAPPER.writeValueAsString(sparkPortPairSchedule)).iterator()).repartition(1);
        javaRDD.saveAsTextFile(transformerOutputFileName);
        log.info("File Written to Transformer");
        Dataset<Row> finalDataFrame = spark.createDataFrame(finalRdd, SparkPortPairSchedule.class);
        Dataset<Row> singleDataFrame = finalDataFrame.repartition(1);
        singleDataFrame.write().mode("append").json(outputFileName);
        log.info("File Written to Outbound");
    }

    private JavaRDD<Row> getJavaRdd(String bucket, String folder, String scac, String processDate) {
        String fileName = bucket + BACK_SLASH + folder + BACK_SLASH + scac + BACK_SLASH + processDate + BACK_SLASH + MOST_RECENT_PORT_PAIR + BACK_SLASH + STAR;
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
                transformerOutputFileName + PART_00000,
                null,
                projections
        );
        return metaData;
    }

    private String getOutputFileName() {
        String transformerOutputFileName = S3_Prefix + oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3TransformerBucket() + BACK_SLASH +
                UUID.randomUUID().toString() + BACK_SLASH;
        log.info("Output File: " + transformerOutputFileName);
        return transformerOutputFileName;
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
}

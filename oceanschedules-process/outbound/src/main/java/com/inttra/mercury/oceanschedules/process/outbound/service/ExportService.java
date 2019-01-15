package com.inttra.mercury.oceanschedules.process.outbound.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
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

import java.io.IOException;
import java.io.Serializable;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.inttra.mercury.oceanschedules.process.outbound.preference.model.CustomAdapters;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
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
    private JavaRDD<Row> fullJavaRDD;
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
    private final InformationLogger informationLogger;
    private final CSVWrite csvWrite;

    @Inject
    public ExportService(OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                         SubscriptionServiceImpl subscriptionServiceImpl,
                         PreferenceResolver preferenceResolver,
                         SQSClient sqsClient,
                         AliasServiceImpl aliasServiceImpl,
                         NetworkParticipantServiceImpl networkParticipantServiceImpl,
                         S3WorkspaceService s3WorkspaceService,
                         InformationLogger informationLogger,
                         CSVWrite csvWrite) {
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
        this.subscriptionServiceImpl = subscriptionServiceImpl;
        this.preferenceResolver = preferenceResolver;
        this.sqsClient = sqsClient;
        this.aliasServiceImpl = aliasServiceImpl;
        this.networkParticipantServiceImpl = networkParticipantServiceImpl;
        this.s3WorkspaceService = s3WorkspaceService;
        this.informationLogger = informationLogger;
        this.csvWrite = csvWrite;

        sparkConf = new SparkConf().setAppName("OsOutboundProcess").setMaster("yarn");
        sparkConf.set("spark.executor.instances", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorInstances());
        sparkConf.set("spark.executor.cores", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorCores());
        sparkConf.set("spark.executor.memory", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorMemory());
        sparkConf.set("spark.driver.maxResultSize", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDriverMaxResultSize());
        sparkConf.set("spark.dynamicAllocation.enabled", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDynamicAllocation());
        LogManager.getLogger("org").setLevel(Level.ERROR);
        LogManager.getLogger("akka").setLevel(Level.ERROR);
    }

    public void exportCarrierScheduleData(String scac, Set<String> inttraCompanyIds, String outboundProcessingDate, String fullDateFolder, String deltaDateFolder) throws Exception {
        Set<Subscription> subscriptions = findSubscriptions(inttraCompanyIds);
        Set<ScheduleExportSummary> exportSummaries = preferenceResolver.buildScheduleExportSummaries(scac, subscriptions, outboundProcessingDate);
        loadOsData(exportSummaries, scac, fullDateFolder, deltaDateFolder, outboundProcessingDate);
        informationLogger.addInfoLog(String.format("Customer exports completed for scac %s", scac));
    }

    private void loadOsData(Set<ScheduleExportSummary> scheduleExportSummaries, String scac, String fullDateFolder, String deltaDateFolder, String outboundProcessingDate) {
        if (scheduleExportSummaries == null || scheduleExportSummaries.isEmpty()) {
            throw new IllegalArgumentException(String.format("Could not convert any OS Subscriptions to Schedule Export Summaries. Could not process data for this SCAC %s", scac));
        }
        jsc = JavaSparkContext.fromSparkContext(SparkContext.getOrCreate(sparkConf));
        spark = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate();
        fullJavaRDD = getJavaRdd(oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket(),
                oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3InputPath(), scac, fullDateFolder);
        informationLogger.addInfoLog("Count of Full Dataset port pairs - " + fullJavaRDD.count());
        if (deltaDateFolder != null) {
            deltaJavaRDD = getDeltaJavaRDD(oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket(),
                    oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3DeltaPath(), scac, deltaDateFolder);
            informationLogger.addInfoLog("Count of Delta Dataset port pairs - " + deltaJavaRDD.count());
        } else {
            informationLogger.addWarnLog("Date for delta folder was not provided");
        }
        scheduleExportSummaries.parallelStream().forEach((ScheduleExportSummary scheduleExportSummary) ->
                loadOsDataPerCustomer(scheduleExportSummary, deltaDateFolder, outboundProcessingDate));
    }

    private void loadOsDataPerCustomer(ScheduleExportSummary scheduleExportSummary, String deltaDateFolder, String outboundProcessingDate) {
        String inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
        informationLogger.addInfoLog(String.format("%s - Start Company Export", inttraCompanyId));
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
            if (deltaDateFolder != null) {
                JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDDFiltered = deltaJavaRDD.map(createSparkPortPairSchedule).filter(Objects::nonNull);
                groupAndSaveDataset(sparkPortPairScheduleJavaRDDFiltered, inttraCompanyId, scheduleExportSummary, outboundProcessingDate);
            } else {
                informationLogger.addErrorLog(String.format("%s - Delta export requested but no delta file found", inttraCompanyId));
            }
        } else {
            JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDDFiltered = fullJavaRDD.map(createSparkPortPairSchedule).filter(Objects::nonNull);
            groupAndSaveDataset(sparkPortPairScheduleJavaRDDFiltered, inttraCompanyId, scheduleExportSummary, outboundProcessingDate);
        }
    }

    private void groupAndSaveDataset(JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDDFiltered, String inttraCompanyId, ScheduleExportSummary scheduleExportSummary, String outboundProcessingDate) {
        JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDD = groupSchedulesByKey(sparkPortPairScheduleJavaRDDFiltered);
        informationLogger.addInfoLog(String.format("%s - count of filtered port pairs - %s", inttraCompanyId, sparkPortPairScheduleJavaRDD.count()));
        if (sparkPortPairScheduleJavaRDD.count() != 0) {
            saveToS3(sparkPortPairScheduleJavaRDD, scheduleExportSummary, outboundProcessingDate);
        } else {
            informationLogger.addWarnLog(String.format("%s - No filtered port pairs to write", inttraCompanyId));
        }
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
            throw new IllegalArgumentException("OS Subscriptions could not be found");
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
                        String customAdapter = scheduleExportSummary.getScheduleExportRequest().getCustomAdapter().name();
                        if (customAdapter.equalsIgnoreCase("cng_csv_export")) {
                            csvWrite.writeCSVFiles(sparkPortPairScheduleGroupList, scheduleExportSummary);
                        } else {
                            writeToS3AndSendSQSMessage(transformerBucketName, sparkPortPairScheduleGroupList, scheduleExportSummary, outputFileName, inttraCompanyId);
                        }
                        sparkPortPairScheduleGroupList.clear();
                    }
                }
            }
            if (count != 0) {
                addToScheduleGroupList(listMap, sparkPortPairScheduleList, sparkPortPairScheduleGroupList);
                String customAdapter = scheduleExportSummary.getScheduleExportRequest().getCustomAdapter().name();
                if (customAdapter.equalsIgnoreCase("cng_csv_export")) {
                    csvWrite.writeCSVFiles(sparkPortPairScheduleGroupList, scheduleExportSummary);
                } else {
                    writeToS3AndSendSQSMessage(transformerBucketName, sparkPortPairScheduleGroupList, scheduleExportSummary, outputFileName, inttraCompanyId);
                }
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
                writeToS3LargeFileAndSendSQSMessage(transformerBucketName, sparkPortPairScheduleGroupList, scheduleExportSummary, outputFileName, inttraCompanyId);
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

    private void createMetaDataAndSendSQSMessage(ScheduleExportSummary scheduleExportSummary, String transformerOutputFileName, String inttraCompanyId) {
        try {
            MetaData metaData = buildMetaData(scheduleExportSummary, transformerOutputFileName);
            String content = OBJECT_MAPPER.writeValueAsString(metaData);
            informationLogger.addInfoLog(String.format("%s - Metadata - %s", inttraCompanyId, content));
            sqsClient.sendMessage(oceanSchedulesOutboundProcessorConfiguration.getOutQueueUrl(), content);
            informationLogger.addInfoLog(String.format("%s - Submitted message to Transformer", inttraCompanyId));
        } catch (Exception ex) {
            informationLogger.addErrorLog(String.format("%s - SQS Message Failure due to %s", inttraCompanyId, ex));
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
            String inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
            Integer participantId = extractParticipantId(scheduleExportSummary.getLogContext().getScac(), inttraCompanyId);
            Integer ownerId = extractOwnerId(scheduleExportSummary.getLogContext().getInttraCompanyId());
            if (participantId != null && ownerId != null) {
                Optional<Alias> aliasOptional = aliasServiceImpl.findAlias(participantId, ownerId);
                if (aliasOptional.isPresent()) {
                    Alias alias = aliasOptional.get();
                    scheduleExportSummary.getLogContext().setScac(alias.getAlias());
                    return alias.getAlias();
                }
            }
            informationLogger.addErrorLog(String.format("%s - Alias requested but cannot be resolved", inttraCompanyId));
        }
        return null;
    }

    private Integer extractParticipantId(String scac, String inttraCompanyId) {
        Optional<NetworkParticipant> networkParticipantScacOptional = networkParticipantServiceImpl.getByScacCode(scac);
        if (networkParticipantScacOptional.isPresent()) {
            return networkParticipantScacOptional.get().getId();
        }
        informationLogger.addErrorLog(String.format("%s - No Network Participant found for given scac %s", inttraCompanyId, scac));
        return null;
    }

    private Integer extractOwnerId(String inttraCompanyId) {
        Optional<NetworkParticipant> networkParticipantInttraCompanyIdOptional = networkParticipantServiceImpl.getByInttraCompanyId(inttraCompanyId);
        if (networkParticipantInttraCompanyIdOptional.isPresent()) {
            return networkParticipantInttraCompanyIdOptional.get().getId();
        }
        informationLogger.addErrorLog(String.format("%s - No Network Participant found for given inttra company id", inttraCompanyId));
        return null;
    }

    private void writeToS3(String bucketName, String transformerOutputFileName, List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList, String inttraCompanyId) throws Exception {
        informationLogger.addInfoLog(String.format("%s - Output Filename: %s", inttraCompanyId, transformerOutputFileName));
        String content = OBJECT_MAPPER.writeValueAsString(sparkPortPairScheduleGroupList);
        s3WorkspaceService.putObject(bucketName, transformerOutputFileName, content);
        informationLogger.addInfoLog(String.format("%s - File Written to S3", inttraCompanyId));
    }

    private void writeToS3LargeFile(String bucketName, String fileName, List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList, String inttraCompanyId) throws Exception {
        informationLogger.addInfoLog(String.format("%s - Output Filename: %s", inttraCompanyId, fileName));
        String tempFilename = String.format("/tmp/%s.txt", UUID.randomUUID().toString());
        OBJECT_MAPPER.writeValue(new File(tempFilename), sparkPortPairScheduleGroupList);
        informationLogger.addInfoLog(String.format("%s - File Written to local directory: %s", inttraCompanyId, tempFilename));
        File file = new File(tempFilename);
        s3WorkspaceService.multiPartUpload(bucketName, fileName, file);
        informationLogger.addInfoLog(String.format("%s - File Written to S3", inttraCompanyId));
        if (file.delete()) {
            informationLogger.addInfoLog(String.format("%s - Successfully deleted temp file", inttraCompanyId));
        } else {
            informationLogger.addWarnLog(String.format("%s - Failed to delete temp file", inttraCompanyId));
        }
    }


    private void writeToS3AndSendSQSMessage(String transformerBucketName,
                                            List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList,
                                            ScheduleExportSummary scheduleExportSummary,
                                            String targetFileName,
                                            String inttraCompanyId) {
        try {
            String transformerOutputFileName = targetFileName + UUID.randomUUID().toString() + ".json";
            writeToS3(transformerBucketName, transformerOutputFileName, sparkPortPairScheduleGroupList, inttraCompanyId);
            createMetaDataAndSendSQSMessage(scheduleExportSummary, transformerOutputFileName, inttraCompanyId);
        } catch (Exception ex) {
            informationLogger.addErrorLog(String.format("%s - Exception due to %s", inttraCompanyId, ex));
        }
    }

    private void writeToS3LargeFileAndSendSQSMessage(String transformerBucketName,
                                                     List<List<List<DeltaPortPairSchedule>>> sparkPortPairScheduleGroupList,
                                                     ScheduleExportSummary scheduleExportSummary,
                                                     String targetFileName,
                                                     String inttraCompanyId) {
        try {
            String transformerOutputFileName = targetFileName + UUID.randomUUID().toString() + ".json";
            writeToS3LargeFile(transformerBucketName, transformerOutputFileName, sparkPortPairScheduleGroupList, inttraCompanyId);
            createMetaDataAndSendSQSMessage(scheduleExportSummary, transformerOutputFileName, inttraCompanyId);
        } catch (Exception ex) {
            informationLogger.addErrorLog(String.format("%s - Exception due to %s", inttraCompanyId, ex));
        }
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

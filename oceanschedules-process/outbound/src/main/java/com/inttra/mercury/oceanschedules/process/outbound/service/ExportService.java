package com.inttra.mercury.oceanschedules.process.outbound.service;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.networkservices.alias.AliasServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.alias.model.Alias;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigDefaultValues;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigKeys;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.config.SparkConfig;
import com.inttra.mercury.oceanschedules.process.outbound.model.DeltaPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.outbound.preference.ExportPreferenceValidatorBuilder;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.service.adapters.ExportAdapter;
import com.inttra.mercury.oceanschedules.process.outbound.service.adapters.ExportAdapterFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.SparkContext;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.Function;
import org.apache.spark.broadcast.Broadcast;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.StructType;
import scala.Tuple2;

import java.io.Serializable;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static org.apache.spark.sql.functions.regexp_replace;

@Slf4j
public class ExportService implements Serializable {
    private final static StructType SPARK_PORT_PAIR_STRUCT = Encoders.bean(DeltaPortPairSchedule.class).schema();
    private final static String BACK_SLASH = "/";
    private final static String STAR = "*";
    private final static String MOST_RECENT_PORT_PAIR = "most_recent_port_pair";
    private final static String S3_Prefix = "s3://";
    private static final String S3A_PREFIX = "s3a://";
    private final static String KEY_DELIMITER = "_";
    private final static int LLOYDS_CHARACTER_LIMIT = 7;
    private final static int LLOYDS_CHARACTER_LIMIT_INDEX = LLOYDS_CHARACTER_LIMIT-1;
    private final static String INVALID_LLOYDS_CODE = "9999999";
    private final static String COMPLETED_FILENAME = "completed.txt";
    private final static String COMPLETED_FILE_EXISTS = "exists";
    private final static String CREATE_COMPLETED_FILE = "create";

    // Remove any character that is not between hex values 0x00 and 0xFF
    // For example, Ā has a hex code of 0x100. This character would be removed
    private final static String REMOVE_NON_ISO_8859_1_REGEX = "([^\\x00-\\xFF])";

    // Remove characters in the defined hex value ranges, as per OS Outbound EDIFACT IG
    // These are generally control characters which are non-printable characters
    // 0x00 - 0x09 , 0x0B - 0x0C, 0x0E - 0x1F, 0x7F - 0x9F
    // For example a TAB character has a hex code of 0x09, would be removed
    private final static String REMOVE_CHAR_REGEX = "([\\x00-\\x09\\x0B-\\x0C\\x0E-\\x1F\\x7F-\\x9F])";

    // Remove HTML entities. An HTML entity can be referenced by name, code, or hex value
    // For example & has the following entity values
    // Named: &amp; &AMP;
    // Hex: &#x00026;
    // Code: &#38;
    // Any instances of these entities would be removed.
    private final static String REMOVE_CHAR_ENTITY_REGEX = "(&([a-zA-Z0-9]+|#[0-9]{1,6}|#x[0-9a-fA-F]{1,6});)";
    private final static String REMOVE_INVALID_CHAR_REGEX = REMOVE_NON_ISO_8859_1_REGEX + "|" + REMOVE_CHAR_REGEX + "|" + REMOVE_CHAR_ENTITY_REGEX;

    private final SubscriptionServiceImpl subscriptionServiceImpl;
    private final PreferenceResolver preferenceResolver;
    private final AliasServiceImpl aliasServiceImpl;
    private final NetworkParticipantServiceImpl networkParticipantServiceImpl;
    private final InformationLogger informationLogger;
    private final ExportAdapterFactory exportAdapterFactory;
    private final S3WorkspaceService s3WorkspaceService;

    private SparkConf sparkConf;
    private OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;
    private JavaRDD<Row> fullJavaRDD;
    private JavaRDD<Row> deltaJavaRDD;

    @Inject
    public ExportService(OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                         SubscriptionServiceImpl subscriptionServiceImpl,
                         PreferenceResolver preferenceResolver,
                         AliasServiceImpl aliasServiceImpl,
                         NetworkParticipantServiceImpl networkParticipantServiceImpl,
                         InformationLogger informationLogger,
                         ExportAdapterFactory exportAdapterFactory,
                         S3WorkspaceService s3WorkspaceService) {
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
        this.subscriptionServiceImpl = subscriptionServiceImpl;
        this.preferenceResolver = preferenceResolver;
        this.aliasServiceImpl = aliasServiceImpl;
        this.networkParticipantServiceImpl = networkParticipantServiceImpl;
        this.informationLogger = informationLogger;
        this.exportAdapterFactory = exportAdapterFactory;
        this.s3WorkspaceService = s3WorkspaceService;

        sparkConf = new SparkConf().setAppName("OsOutboundProcess").setMaster(SparkConfigDefaultValues.SPARK_MASTER.getDefaultValue());
        SparkConfig sparkConfig = oceanSchedulesOutboundProcessorConfiguration.getSparkConfig();

        sparkConf.set(SparkConfigKeys.SPARK_DRIVER_MAXRESULTSIZE.key, sparkConfig.getDriverMaxResultSize());
        sparkConf.set(SparkConfigKeys.SPARK_DRIVER_MEMORY.getKey(), sparkConfig.getDriverMemory());
        sparkConf.set(SparkConfigKeys.SPARK_EXECUTOR_MEMORY.key, sparkConfig.getExecutorMemory());
        sparkConf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_FAST_UPLOAD.getKey(), sparkConfig.getHadoopFsS3aFastUpload());
        sparkConf.set(SparkConfigKeys.SPARK_HADOOP_VALIDATEOUTPUTSPECS.getKey(), sparkConfig.getHadoopValidateOutputSpecs());
        sparkConf.set(SparkConfigKeys.SPARK_KRYOSERIALIZER_BUFFER.getKey(), sparkConfig.getKryoserializerBuffer());
        sparkConf.set(SparkConfigKeys.SPARK_EXECUTOR_INSTANCES.key, sparkConfig.getExecutorInstances());
        sparkConf.set(SparkConfigKeys.SPARK_EXECUTOR_CORES.key, sparkConfig.getExecutorCores());
        if (!Strings.isNullOrEmpty(sparkConfig.getTempDir())) {
            sparkConf.set(SparkConfigKeys.SPARK_LOCAL_TEMP.getKey(), sparkConfig.getTempDir());
        }

        // Non yaml configurable
        sparkConf.set("spark.hadoop.mapreduce.fileoutputcommitter.algorithm.version","2");
        sparkConf.set("spark.hadoop.mapreduce.fileoutputcommitter.cleanup-failures.ignored","true");
        sparkConf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.key, SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.getDefaultValue());
        sparkConf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_CONNECTION_MAX.key, SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_CONNECTION_MAX.getDefaultValue());
        sparkConf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_THREADS_MAX.key, SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_THREADS_MAX.getDefaultValue());
        sparkConf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_ATTEMPTS_MAXIMUM.key, SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_ATTEMPTS_MAXIMUM.getDefaultValue());
        sparkConf.set(SparkConfigKeys.SPARK_SERIALIZER.key, SparkConfigDefaultValues.SPARK_SERIALIZER.getDefaultValue());
        sparkConf.set("spark.sql.jsonGenerator.ignoreNullFields", "false");
        sparkConf.registerKryoClasses(new Class[]{DeltaPortPairSchedule.class, PortPairSchedule.class});

/*
        sparkConf.set("spark.dynamicAllocation.enabled", sparkConfig.getDynamicAllocation());
        // cleanup worker directories, check every 5 minutes
        sparkConf.set("spark.worker.cleanup.enabled", "true");
        sparkConf.set("spark.worker.cleanup.interval", "600");
        sparkConf.set("spark.executor.memoryOverhead","1000");
        sparkConf.set("spark.driver.memoryOverhead","1000");
        LogManager.getLogger("org").setLevel(Level.ERROR);
        LogManager.getLogger("akka").setLevel(Level.ERROR);
*/
    }

    public void exportCarrierScheduleData(String scac, Set<String> inttraCompanyIds, String outboundProcessingDate, String fullDateFolder, String deltaDateFolder, String rootWorkflowId) throws Exception {
        informationLogger.addInfoLog(String.format("Customer exports started for scac %s", scac));
        Set<Subscription> subscriptions = findSubscriptions(inttraCompanyIds);
        Set<ScheduleExportSummary> exportSummaries = preferenceResolver.buildScheduleExportSummaries(scac, subscriptions, outboundProcessingDate, rootWorkflowId);
        loadOsData(exportSummaries, scac, fullDateFolder, deltaDateFolder, outboundProcessingDate);
        informationLogger.addInfoLog(String.format("Customer exports completed for scac %s", scac));
    }

    private void loadOsData(Set<ScheduleExportSummary> scheduleExportSummaries, String scac, String fullDateFolder, String deltaDateFolder, String outboundProcessingDate) throws Exception {
        if (scheduleExportSummaries == null || scheduleExportSummaries.isEmpty()) {
            throw new IllegalArgumentException(String.format("Could not convert any OS Subscriptions to Schedule Export Summaries. Could not process data for this SCAC %s", scac));
        }
        final AtomicBoolean outputToAllCustomers = new AtomicBoolean(true);
        try (JavaSparkContext jsc = JavaSparkContext.fromSparkContext(SparkContext.getOrCreate(sparkConf))) {
            try (SparkSession spark = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate()) {
                fullJavaRDD = getJavaRdd(oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket(),
                        oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3InputPath(), scac, fullDateFolder, spark);
                informationLogger.addInfoLog("Count of Full Dataset port pairs - " + fullJavaRDD.count());
                if (deltaDateFolder != null) {
                    deltaJavaRDD = getDeltaJavaRDD(oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket(),
                            oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3DeltaPath(), scac, deltaDateFolder, spark);
                    informationLogger.addInfoLog("Count of Delta Dataset port pairs - " + deltaJavaRDD.count());
                } else {
                    informationLogger.addWarnLog("Date for delta folder was not provided");
                }
                informationLogger.addInfoLog(String.format("Available threads are: %s", Runtime.getRuntime().availableProcessors()));
                ForkJoinPool forkJoinPool = new ForkJoinPool(6);
                forkJoinPool.submit(() ->
                        scheduleExportSummaries.parallelStream().forEach((ScheduleExportSummary scheduleExportSummary) ->
                                outputToAllCustomers.compareAndSet(true, loadOsDataPerCustomer(scheduleExportSummary, deltaDateFolder, outboundProcessingDate, jsc)))
                ).get();
                forkJoinPool.shutdown();
                spark.catalog().clearCache();
                jsc.stop();
            }
        }
        if (!outputToAllCustomers.get()) {
            throw new Exception("FAILED TO CREATE OS OUTBOUND FILES FOR ALL CUSTOMERS");
        }
    }

    private boolean loadOsDataPerCustomer(ScheduleExportSummary scheduleExportSummary, String deltaDateFolder, String outboundProcessingDate, JavaSparkContext jsc) {
        if (completedFileProcessing(scheduleExportSummary, outboundProcessingDate, COMPLETED_FILE_EXISTS)) {
            return true;
        }
        String inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
        informationLogger.addInfoLog(String.format("%s - Start Company Export", inttraCompanyId));
        try {
            List<Predicate<DeltaPortPairSchedule>> preferenceValidator = new ExportPreferenceValidatorBuilder(scheduleExportSummary).buildPreferenceValidator();
            String aliasOrScac = resolveAliasOrDefaultToScac(scheduleExportSummary);
            scheduleExportSummary.getLogContext().setAliasOrScac(aliasOrScac);
            Broadcast<String> aliasOrScacBroadcast = jsc.broadcast(aliasOrScac);

            Boolean allowsRoroBb = scheduleExportSummary.getScheduleExportRequest().getIncludeRoroBb() != null ? scheduleExportSummary.getScheduleExportRequest().getIncludeRoroBb() : Boolean.FALSE;
            scheduleExportSummary.getLogContext().setAllowsRoroBb(allowsRoroBb);
            Broadcast<Boolean> allowRoroBbBroadcast = jsc.broadcast(allowsRoroBb);

            Broadcast<List<Predicate<DeltaPortPairSchedule>>> predicateBroadcast = jsc.broadcast(preferenceValidator);
            Function createSparkPortPairSchedule = (Function<Row, DeltaPortPairSchedule> & Serializable) row -> {
                DeltaPortPairSchedule portPair = setSparkPortPairSchedule(row, aliasOrScacBroadcast.value(), allowRoroBbBroadcast.value());
                Predicate<DeltaPortPairSchedule> finalPredicate = predicateBroadcast.value()
                        .stream().reduce(Predicate::and).orElse(t -> false);
                boolean withinPreferences = finalPredicate.test(portPair);
                if (withinPreferences) {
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
        } catch (Exception e) {
            informationLogger.addErrorLog(String.format("%s - FAILED TO CREATE OS OUTBOUND FILES for %s, due to %s", inttraCompanyId, scheduleExportSummary.getLogContext().getScac(), e.getMessage()));
            return false;
        }
        completedFileProcessing(scheduleExportSummary, outboundProcessingDate, CREATE_COMPLETED_FILE);
        return true;
    }

    private boolean completedFileProcessing(ScheduleExportSummary scheduleExportSummary, String outboundProcessingDate, String action) {
        String inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
        String scac = scheduleExportSummary.getLogContext().getScac();
        String s3Bucket = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket();
        String processedFile =  oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3OutputPath() +
                BACK_SLASH + outboundProcessingDate +
                BACK_SLASH + scac +
                BACK_SLASH + inttraCompanyId +
                KEY_DELIMITER + COMPLETED_FILENAME;
        if (COMPLETED_FILE_EXISTS.equalsIgnoreCase(action)) {
            List<S3ObjectSummary> s3Objects = s3WorkspaceService.getS3Objects(s3Bucket, processedFile);
            if (s3Objects == null || s3Objects.size() ==  0) {
                return false;
            }
            informationLogger.addWarnLog(String.format("%s - Already processed SCAC Code %s for this customer. Skipping", inttraCompanyId, scac));
            return true;
        } else if (CREATE_COMPLETED_FILE.equalsIgnoreCase(action)) {
            String content = buildDurationMessage(scheduleExportSummary.getExportStartTime());
            informationLogger.addInfoLog(String.format("%s - %s", inttraCompanyId, content));
            s3WorkspaceService.putObject(s3Bucket, processedFile, content);
        }
        return true;
    }

    private String buildDurationMessage(ZonedDateTime startTime) {
        ZonedDateTime completionTime = ZonedDateTime.now(ZoneId.of("UTC"));
        long durationInSeconds = Duration.between(startTime, completionTime).getSeconds();
        double duration;
        String durationLabel;
        if (durationInSeconds < 60 ) {
            duration = durationInSeconds / 1.0;
            durationLabel = "seconds";
        } else {
            duration = durationInSeconds / 60.0;
            durationLabel = "minutes";
        }
        return String.format("Completed processing at %s, with a duration of %.2f %s", completionTime.format(ObjectMapperUtil.UTC_DATE_TIME_FORMATTER), duration, durationLabel);
    }

    private void groupAndSaveDataset(JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDDFiltered, String inttraCompanyId, ScheduleExportSummary scheduleExportSummary, String outboundProcessingDate) {
        JavaRDD<DeltaPortPairSchedule> sparkPortPairScheduleJavaRDD = groupSchedulesByKey(sparkPortPairScheduleJavaRDDFiltered);
        informationLogger.addInfoLog(String.format("%s - count of filtered port pairs - %s", inttraCompanyId, sparkPortPairScheduleJavaRDD.count()));
        if (sparkPortPairScheduleJavaRDD.count() != 0) {
            ExportAdapter exportAdapter = exportAdapterFactory.getAdapter(scheduleExportSummary.getScheduleExportRequest().getCustomAdapter());
            exportAdapter.saveToS3(sparkPortPairScheduleJavaRDD, scheduleExportSummary, outboundProcessingDate);
        } else {
            informationLogger.addWarnLog(String.format("%s - No filtered port pairs to write", inttraCompanyId));
        }
    }

    private Set<Subscription> findSubscriptions(Set<String> inttraCompanyIds) {
        Set<Subscription> subscriptions;
        if (inttraCompanyIds == null || inttraCompanyIds.isEmpty()) {
            subscriptions = subscriptionServiceImpl.getAllSubscriptions()
                    .stream()
                    .filter(Subscription::getActiveFlag)
                    .collect(Collectors.toSet());
        } else {
            subscriptions = inttraCompanyIds.stream()
                    .map((String inttraCompanyId) -> {
                        return subscriptionServiceImpl.getIndividualSubscription(inttraCompanyId.trim());
                    })
                    .filter(Objects::nonNull)
                    .flatMap(Collection::stream)
                    .filter(Subscription::getActiveFlag)
                    .collect(Collectors.toSet());
        }
        if (subscriptions.isEmpty()) {
            throw new IllegalArgumentException("OS Subscriptions could not be found");
        }
        return subscriptions;
    }

    private static DeltaPortPairSchedule setSparkPortPairSchedule(Row row, String aliasOrScac, Boolean allowsRoroBb) {
        DeltaPortPairSchedule sparkPortPairSchedule = new DeltaPortPairSchedule();
        sparkPortPairSchedule.setShortenedScheduleId(row.getAs("shortenedScheduleId"));
        sparkPortPairSchedule.setHashString(row.getAs("hashString"));
        sparkPortPairSchedule.setInterchangeTimestamp(row.getAs("interchangeTimestamp"));
        sparkPortPairSchedule.setActionType(row.getAs("actionType"));
        sparkPortPairSchedule.setDocumentTimestamp(row.getAs("documentTimestamp"));
        sparkPortPairSchedule.setScacCode(aliasOrScac);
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
        Boolean validLloydsNumber = row.getAs("validLloydsNumber");
        sparkPortPairSchedule.setValidLloydsNumber(Objects.requireNonNullElseGet(validLloydsNumber, () -> checkLloydsCodeValid(sparkPortPairSchedule.getLloydsNumber())));
        sparkPortPairSchedule.setDeltaFlag(row.getAs("deltaFlag"));
        sparkPortPairSchedule.setAllowsRORO(allowsRoroBb?row.getAs("allowsRORO"):null);
        sparkPortPairSchedule.setAllowsBreakbulk(allowsRoroBb?row.getAs("allowsBreakbulk"):null);
        sparkPortPairSchedule.setCreatedDate(row.getAs("createdDate"));
        return sparkPortPairSchedule;
    }


    private JavaRDD<Row> getJavaRdd(String bucket, String folder, String scac, String processDate, SparkSession spark) {
        String fileName = bucket + BACK_SLASH + folder + BACK_SLASH + scac + BACK_SLASH + processDate + BACK_SLASH  + STAR;
        Dataset<Row> outboundPortPairs = spark.read().schema(SPARK_PORT_PAIR_STRUCT).format("org.apache.spark.sql.execution.datasources.json.JsonFileFormat").json(S3A_PREFIX + fileName);
        return removeCharacters(outboundPortPairs, REMOVE_INVALID_CHAR_REGEX).javaRDD();
    }

    private JavaRDD<Row> getDeltaJavaRDD(String bucket, String folder, String scac, String processDate, SparkSession spark) {
        String fileName = bucket + BACK_SLASH + folder + BACK_SLASH + scac + BACK_SLASH + processDate + BACK_SLASH + STAR;
        Dataset<Row> outboundPortPairs = spark.read().schema(SPARK_PORT_PAIR_STRUCT).format("org.apache.spark.sql.execution.datasources.json.JsonFileFormat").json(S3A_PREFIX + fileName);
        return removeCharacters(outboundPortPairs, REMOVE_INVALID_CHAR_REGEX).javaRDD();
    }

    private Dataset<Row> removeCharacters( Dataset<Row> sourceDataset, String regex) {
        return sourceDataset
                .withColumn("companyName", regexp_replace(sourceDataset.col("companyName"), regex, ""))
                .withColumn("conveyanceReferenceNumber", regexp_replace(sourceDataset.col("conveyanceReferenceNumber"), regex, ""))
                .withColumn("vesselOwner", regexp_replace(sourceDataset.col("vesselOwner"), regex, ""))
                .withColumn("lloydsNumber", regexp_replace(sourceDataset.col("lloydsNumber"), regex, ""))
                .withColumn("vesselName", regexp_replace(sourceDataset.col("vesselName"), regex, ""))
                .withColumn("voyageNumber", regexp_replace(sourceDataset.col("voyageNumber"), regex, ""))
                .withColumn("alternateVoyageNumber", regexp_replace(sourceDataset.col("alternateVoyageNumber"), regex, ""))
                .withColumn("serviceName", regexp_replace(sourceDataset.col("serviceName"), regex, ""))
                .withColumn("loadPortName", regexp_replace(sourceDataset.col("loadPortName"), regex, ""))
                .withColumn("destinationPortName", regexp_replace(sourceDataset.col("destinationPortName"), regex, ""));
    }

    private String resolveAliasOrDefaultToScac(ScheduleExportSummary scheduleExportSummary) {
        Boolean acceptAlias = scheduleExportSummary.getScheduleExportRequest().getAcceptAlias();
        String scac = scheduleExportSummary.getLogContext().getScac();
        if (acceptAlias != null && acceptAlias) {
            String inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
            Integer participantId = extractParticipantId(scac, inttraCompanyId);
            Integer ownerId = extractOwnerId(scheduleExportSummary.getLogContext().getInttraCompanyId());
            if (participantId != null && ownerId != null) {
                Optional<Alias> aliasOptional = aliasServiceImpl.findAlias(participantId, ownerId);
                if (aliasOptional.isPresent()) {
                    Alias alias = aliasOptional.get();
                    return alias.getAlias();
                }
            }
            informationLogger.addErrorLog(String.format("%s - Alias requested but cannot be resolved", inttraCompanyId));
        }
        return scac;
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

    private static Boolean checkLloydsCodeValid(String lloydsCode) {
        if (lloydsCode != null &&
                lloydsCode.length() == LLOYDS_CHARACTER_LIMIT &&
                !INVALID_LLOYDS_CODE.equals(lloydsCode)) {
            int sum = 0;
            for (int j = 0; j < LLOYDS_CHARACTER_LIMIT_INDEX; j++) {
                char c = lloydsCode.charAt(j);
                if ('0' <= c && c <= '9') {
                    sum += (c - 48) * (LLOYDS_CHARACTER_LIMIT-j);
                } else {
                    sum = 0;
                    break;
                }
            }
            return ((sum != 0) && ((sum % 10) == (lloydsCode.charAt(LLOYDS_CHARACTER_LIMIT_INDEX) - 48)));
        }
        return false;
    }
}

package com.inttra.mercury.oceanschedules.process.outbound.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.preference.ExportPreferenceValidatorBuilder;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.Set;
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
    private final static String JSON = "json";

    @Inject
    public ExportService(OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                         SubscriptionServiceImpl subscriptionServiceImpl,
                         PreferenceResolver preferenceResolver) {
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
        this.subscriptionServiceImpl = subscriptionServiceImpl;
        this.preferenceResolver = preferenceResolver;

        sparkConf = new SparkConf().setAppName("OsOutboundProcess").setMaster("yarn");
        sparkConf.set("spark.executor.instances", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorInstances());
        sparkConf.set("spark.executor.cores", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorCores());
        sparkConf.set("spark.executor.memory", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorMemory());
        sparkConf.set("spark.driver.memory", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDriverMemory());
        sparkConf.set("spark.driver.maxResultSize", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDriverMaxResultSize());
        sparkConf.set("spark.dynamicAllocation.enabled", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDynamicAllocation());
    }

    public void exportCarrierScheduleData(String scac, Set<String> inttraCompanyIds, String processDate) {
        if (scac != null && processDate != null) {
            Set<Subscription> subscriptions = findSubscriptions(inttraCompanyIds);
            Set<ScheduleExportSummary> exportSummaries = preferenceResolver.buildScheduleExportSummaries(scac, subscriptions, processDate);
            loadOsData(exportSummaries, scac, processDate);
            log.info("Process Completed");
        } else {
            throw new IllegalArgumentException("ExportService -> exportCarrierScheduleData -> Missing scac or processDate");
        }
    }

    private void loadOsData(Set<ScheduleExportSummary> scheduleExportSummaries, String scac, String processDate) {
        if (scheduleExportSummaries == null) {
            throw new IllegalArgumentException("ExportService -> loadOsData -> Missing data to process os export");
        }
        String fileName = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket() + BACK_SLASH + oceanSchedulesOutboundProcessorConfiguration.
                getS3Config().getS3InputPath() + BACK_SLASH + scac + BACK_SLASH + processDate + BACK_SLASH + MOST_RECENT_PORT_PAIR + BACK_SLASH + STAR;
        String deltaFileName = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket() + BACK_SLASH + oceanSchedulesOutboundProcessorConfiguration.
                getS3Config().getS3DeltaPath() + BACK_SLASH + scac + BACK_SLASH + processDate + BACK_SLASH + MOST_RECENT_PORT_PAIR + BACK_SLASH + STAR;
        JavaSparkContext jsc = JavaSparkContext.fromSparkContext(SparkContext.getOrCreate(sparkConf));
        SparkSession spark = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate();
        Dataset<Row> outboundPortPairs = spark.read().schema(SPARK_PORT_PAIR_STRUCT).json(S3_Prefix + fileName);
        JavaRDD<Row> javaRDD = outboundPortPairs.javaRDD();
        Dataset<Row> deltaPortPairs = spark.read().schema(SPARK_PORT_PAIR_STRUCT).json(S3_Prefix + deltaFileName);
        JavaRDD<Row> deltaJavaRdd = deltaPortPairs.javaRDD();
        log.info("count of total port pairs - " + javaRDD.count());
        for (ScheduleExportSummary scheduleExportSummary : scheduleExportSummaries) {
            log.info(scheduleExportSummary.toString());
            List<Predicate<SparkPortPairSchedule>> preferenceValidator = new ExportPreferenceValidatorBuilder(scheduleExportSummary).buildPreferenceValidator();
            Broadcast<List<Predicate<SparkPortPairSchedule>>> predicateBroadcast = jsc.broadcast(preferenceValidator);
            Function createSparkPortPairSchedule = (Function<Row, SparkPortPairSchedule> & Serializable) row -> {
                SparkPortPairSchedule portPair = setSparkPortPairSchedule(row);
                Predicate<SparkPortPairSchedule> finalPredicate = predicateBroadcast.value()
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
                JavaRDD<SparkPortPairSchedule> sparkPortPairScheduleJavaRDD = deltaJavaRdd.map(createSparkPortPairSchedule).filter(Objects::nonNull);
                log.info("count of filtered port pairs - " + sparkPortPairScheduleJavaRDD.count());
                saveToS3(sparkPortPairScheduleJavaRDD, scheduleExportSummary, jsc, processDate, spark);
            } else {
                JavaRDD<SparkPortPairSchedule> sparkPortPairScheduleJavaRDD = javaRDD.map(createSparkPortPairSchedule).filter(Objects::nonNull);
                log.info("count of filtered port pairs - " + sparkPortPairScheduleJavaRDD.count());
                saveToS3(sparkPortPairScheduleJavaRDD, scheduleExportSummary, jsc, processDate, spark);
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
                          JavaSparkContext jsc,
                          String processDate,
                          SparkSession spark) {
        String scac = scheduleExportSummary.getLogContext().getScac();
        String inttraCompanyId = scheduleExportSummary.getLogContext().getInttraCompanyId();
        String outputFileName = S3_Prefix + oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3OutputBucket() + BACK_SLASH +
                oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3OutputPath() + BACK_SLASH + processDate + BACK_SLASH +
                inttraCompanyId + BACK_SLASH + scac + BACK_SLASH;
        log.info("Output File: " + outputFileName);
        if (scheduleExportSummary.getScheduleExportRequest().getTransactionsPerFile() != null) {
            List<SparkPortPairSchedule> sparkPortPairScheduleList = sparkPortPairScheduleJavaRDD.collect();
            int transactionsPerFile = scheduleExportSummary.getScheduleExportRequest().getTransactionsPerFile();
            while (sparkPortPairScheduleList.size() >= transactionsPerFile) {
                List<SparkPortPairSchedule> transactionList = sparkPortPairScheduleList.subList(0, transactionsPerFile);
                convertToDataFrameAndWriteToS3(transactionList, jsc, outputFileName, spark);
                sparkPortPairScheduleList.subList(0, transactionsPerFile).clear();
            }
            if (!sparkPortPairScheduleList.isEmpty()) {
                convertToDataFrameAndWriteToS3(sparkPortPairScheduleList, jsc, outputFileName, spark);
            }
        } else {
            Dataset<Row> finalDataFrame = spark.createDataFrame(sparkPortPairScheduleJavaRDD, SparkPortPairSchedule.class);
            log.info("Dataframe count: " + finalDataFrame.count());
            Dataset<Row> singleDataframe = finalDataFrame.repartition(1);
            log.info("Writing Dataframe count: " + finalDataFrame.count());
            singleDataframe.write().mode("append").format(JSON).save(outputFileName);
        }
    }

    private void convertToDataFrameAndWriteToS3(List<SparkPortPairSchedule> sparkPortPairScheduleList,
                                                JavaSparkContext jsc,
                                                String outputFileName,
                                                SparkSession spark) {
        JavaRDD<SparkPortPairSchedule> finalRdd = jsc.parallelize(sparkPortPairScheduleList);
        Dataset<Row> finalDataframe = spark.createDataFrame(finalRdd, SparkPortPairSchedule.class);
        Dataset<Row> singleDataframe = finalDataframe.repartition(1);
        singleDataframe.write().mode("append").format(JSON).save(outputFileName);
    }
}

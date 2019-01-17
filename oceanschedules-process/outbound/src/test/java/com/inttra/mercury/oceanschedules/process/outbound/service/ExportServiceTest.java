package com.inttra.mercury.oceanschedules.process.outbound.service;


import com.google.common.collect.Sets;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.alias.AliasServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.LogContext;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import com.inttra.mercury.oceanschedules.process.outbound.service.adapters.ExportAdapterFactory;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.apache.spark.SparkConf;
import org.apache.spark.SparkContext;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.StructType;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;


@RunWith(JMockit.class)
public class ExportServiceTest {
    private ExportService exportService;

    @Mocked
    OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;

    @Mocked
    SubscriptionServiceImpl subscriptionServiceImpl;

    @Mocked
    PreferenceResolver preferenceResolver;

    @Mocked
    SQSClient sqsClient;

    @Mocked
    AliasServiceImpl aliasServiceImpl;

    @Mocked
    NetworkParticipantServiceImpl networkParticipantServiceImpl;

    @Mocked
    S3WorkspaceService s3WorkspaceService;

    @Mocked
    InformationLogger informationLogger;

    @Mocked
    SparkConf sparkConf;

    @Mocked
    SparkContext sparkContext;

    @Mocked
    JavaSparkContext jsc;

    @Mocked
    SparkSession spark;

    @Mocked
    CSVWrite csvWrite;

    @Mocked Dataset<Row> dataset;

    @Mocked JavaRDD<Row> javaRDD;

    @Mocked
    ExportAdapterFactory exportAdapterFactory;

    @Before
    public void setUp() {
        exportService = new ExportService(oceanSchedulesOutboundProcessorConfiguration,
                subscriptionServiceImpl,
                preferenceResolver,
                sqsClient,
                aliasServiceImpl,
                networkParticipantServiceImpl,
                s3WorkspaceService,
                informationLogger,
                exportAdapterFactory);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoadOsDataNoSummary(){
        Set<ScheduleExportSummary> scheduleExportSummaries = new HashSet<>();
        String scac = "SCAC";
        String fullDateFolder = "2018-12-12";
        String deltaDateFolder = "2018-12-12";
        String outboundProcessingDate = "2018-12-12";

        Deencapsulation.invoke(exportService,
                "loadOsData",
                new Class[]{Set.class, String.class, String.class, String.class, String.class},
                scheduleExportSummaries, scac, fullDateFolder, deltaDateFolder, outboundProcessingDate);
    }

    @Test
    public void testLoadOsDataFullAndDelta(){
        Set<ScheduleExportSummary> scheduleExportSummaries = new HashSet<>();
        String scac = "SCAC";
        String fullDateFolder = "2018-12-12";
        String deltaDateFolder = "2018-12-12";
        String outboundProcessingDate = "2018-12-12";

        new Expectations() {{
            JavaSparkContext.fromSparkContext(SparkContext.getOrCreate((SparkConf)any));
            result = jsc;

            SparkSession.builder().sparkContext((SparkContext)any).getOrCreate();
            result = spark;

            oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket();
            result = "bucket";

            oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3InputPath();
            result = "folder";

            spark.read().schema((StructType) any).json(anyString);
            result = dataset;

            dataset.javaRDD();
            result = javaRDD;
        }};

        scheduleExportSummaries.add(createScheduleExportSummary(
                outboundProcessingDate,
                "CA20",
                true,
                6,
                true,
                false,
                false,
                false,
                100,
                false,
                false,
                802441,
                "CU2000",
                100));

        Deencapsulation.invoke(exportService,
                "loadOsData",
                new Class[]{Set.class, String.class, String.class, String.class, String.class},
                scheduleExportSummaries, scac, fullDateFolder, deltaDateFolder, outboundProcessingDate);

        new Verifications() {{
            dataset.javaRDD();
            times = 2;
        }};
    }

    @Test
    public void testLoadOsDataFullOnly(){
        Set<ScheduleExportSummary> scheduleExportSummaries = new HashSet<>();
        String scac = "SCAC";
        String fullDateFolder = "2018-12-12";
        String deltaDateFolder = null;
        String outboundProcessingDate = "2018-12-12";

        new Expectations() {{
            JavaSparkContext.fromSparkContext(SparkContext.getOrCreate((SparkConf)any));
            result = jsc;

            SparkSession.builder().sparkContext((SparkContext)any).getOrCreate();
            result = spark;

            oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket();
            result = "bucket";

            oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3InputPath();
            result = "folder";

            spark.read().schema((StructType) any).json(anyString);
            result = dataset;

            dataset.javaRDD();
            result = javaRDD;
        }};

        scheduleExportSummaries.add(createScheduleExportSummary(
                outboundProcessingDate,
                "CA20",
                true,
                6,
                true,
                false,
                false,
                false,
                100,
                false,
                false,
                802441,
                "CU2000",
                100));

        Deencapsulation.invoke(exportService,
                "loadOsData",
                new Class[]{Set.class, String.class, String.class, String.class, String.class},
                scheduleExportSummaries, scac, fullDateFolder, deltaDateFolder, outboundProcessingDate);

        new Verifications() {{
            dataset.javaRDD();
            times = 1;
        }};
    }

    private ScheduleExportSummary createScheduleExportSummary(String processDate,
                                                              String excludedScacs,
                                                              boolean acceptFutureDepartureDate,
                                                              int futureDepartureDateWeeksOut,
                                                              boolean acceptFutureArrivalDate,
                                                              boolean acceptSingleVoyageNumber,
                                                              boolean acceptOnlyShortenedScheduleIds,
                                                              boolean receiveDeltaSchedules,
                                                              int transactionsPerFile,
                                                              boolean acceptAlias,
                                                              boolean acceptEstimatedDate,
                                                              int inttraCompanyId,
                                                              String scac,
                                                              int integrationProfileFormatId) {
        ScheduleExportRequest scheduleExportRequest = createScheduleExportRequest(processDate,
                excludedScacs,
                acceptFutureDepartureDate,
                futureDepartureDateWeeksOut,
                acceptFutureArrivalDate,
                acceptSingleVoyageNumber,
                acceptOnlyShortenedScheduleIds,
                receiveDeltaSchedules,
                transactionsPerFile,
                acceptAlias,
                acceptEstimatedDate);

        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(scheduleExportRequest);

        LogContext logContext = new LogContext();
        logContext.setInttraCompanyId(String.valueOf(inttraCompanyId));
        logContext.setScac(scac);
        logContext.setWorkflowId(UUID.randomUUID().toString());
        scheduleExportSummary.setLogContext(logContext);

        scheduleExportSummary.setIntegrationProfileFormatId(String.valueOf(integrationProfileFormatId));
        return scheduleExportSummary;
    }

    private ScheduleExportRequest createScheduleExportRequest(String processDate,
                                                              String excludedScacs,
                                                              boolean acceptFutureDepartureDate,
                                                              int futureDepartureDateWeeksOut,
                                                              boolean acceptFutureArrivalDate,
                                                              boolean acceptSingleVoyageNumber,
                                                              boolean acceptOnlyShortenedScheduleIds,
                                                              boolean receiveDeltaSchedules,
                                                              int transactionsPerFile,
                                                              boolean acceptAlias,
                                                              boolean acceptEstimatedDate) {
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        scheduleExportRequest.setScheduleProcessingStartTime(LocalDateTime.parse(processDate, DataFormatter.getExportPreferenceDateTimeFormatter()));

        Set<String> excludedCarriers = new HashSet<>();
        if (excludedScacs == null) {
            excludedCarriers = null;
        } else if (excludedScacs.contains(",")) {
            excludedCarriers = Sets.newHashSet(excludedScacs.split(","));
        } else {
            excludedCarriers.add(excludedScacs);
        }
        scheduleExportRequest.setExcludeCarrierScacs(excludedCarriers);
        scheduleExportRequest.setAcceptFutureDepartureDate(acceptFutureDepartureDate);
        scheduleExportRequest.setFutureDepartureDateWeeksOut(futureDepartureDateWeeksOut);
        scheduleExportRequest.setAcceptFutureArrivalDate(acceptFutureArrivalDate);
        scheduleExportRequest.setAcceptSingleVoyageNumber(acceptSingleVoyageNumber);
        scheduleExportRequest.setAcceptOnlyShortenedScheduleIds(acceptOnlyShortenedScheduleIds);
        scheduleExportRequest.setIncludePortCombinations(null);
        scheduleExportRequest.setReceiveDeltaSchedules(receiveDeltaSchedules);
        scheduleExportRequest.setTransactionsPerFile(transactionsPerFile);
        scheduleExportRequest.setAcceptAlias(acceptAlias);
        scheduleExportRequest.setAcceptEstimatedDate(acceptEstimatedDate);
        return scheduleExportRequest;
    }

}
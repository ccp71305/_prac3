package com.inttra.mercury.oceanschedules.process.outbound;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.preference.FutureDepartureDatePreference;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.SparkContext;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.Function;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.StructType;

@Slf4j
public class OceanSchedulesOutboundProcess implements Serializable {

    private SparkConf sparkConf;
    private OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;
    private final SubscriptionServiceImpl subscriptionServiceImpl;
    private static final StructType SPARK_PORT_PAIR_STRUCT = Encoders.bean(SparkPortPairSchedule.class).schema();
    private static final String BACK_SLASH = "/";
    private static final String STAR = "*";

    @Inject
    public OceanSchedulesOutboundProcess(OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
            NetworkParticipantServiceImpl networkParticipantServiceImpl,
            SubscriptionServiceImpl subscriptionServiceImpl) {
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
        this.networkParticipantServiceImpl = networkParticipantServiceImpl;
        this.subscriptionServiceImpl = subscriptionServiceImpl;

        sparkConf = new SparkConf().setAppName("OsOutboundProcess").setMaster("yarn");
        sparkConf.set("spark.executor.instances", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorInstances());
        sparkConf.set("spark.executor.cores", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorCores());
        sparkConf.set("spark.executor.memory", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorMemory());
        sparkConf.set("spark.driver.memory", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDriverMemory());
        sparkConf.set("spark.driver.maxResultSize", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDriverMaxResultSize());
        sparkConf.set("spark.dynamicAllocation.enabled", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDynamicAllocation());
    }

    public void exportCarrierScheduleData(String scac, List<String> inttraCompanyIds, String processDate) {
        if (scac != null && processDate != null) {
            List<Subscription> subscriptions = findSubscriptions(inttraCompanyIds);
            List<ScheduleExportRequest> exportRequests = buildScheduleExportRequests(subscriptions);
            loadOsData(exportRequests, scac, processDate);
            log.info("Process Started");
        }
    }

    private void loadOsData(List<ScheduleExportRequest> scheduleExportRequests, String scac, String processDate) {
        String fileName = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket() + BACK_SLASH + oceanSchedulesOutboundProcessorConfiguration.
                getS3Config().getS3InputPath() + BACK_SLASH + scac + BACK_SLASH + processDate + BACK_SLASH + STAR;
        JavaSparkContext jsc = JavaSparkContext.fromSparkContext(SparkContext.getOrCreate(sparkConf));
        SparkSession spark = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate();
        Dataset<Row> outboundPortPairs = spark.read().schema(SPARK_PORT_PAIR_STRUCT).json(fileName);
        FutureDepartureDatePreference preference = new FutureDepartureDatePreference(new ScheduleExportSummary(scheduleExportRequests.get(0)));
        Function filterPortPairSchedule = (Function<Row, SparkPortPairSchedule>) row -> {
            preference.getExportPreferenceFilter().test(row);
            SparkPortPairSchedule sparkPortPairSchedule = new SparkPortPairSchedule();
            return sparkPortPairSchedule;
        };
    }

    private List<Subscription> findSubscriptions(List<String> inttraCompanyIds) {
        List<Subscription> subscriptions;
        if (inttraCompanyIds == null || inttraCompanyIds.isEmpty()) {
            subscriptions = subscriptionServiceImpl.getAllSubscriptions();
        } else {
            subscriptions = inttraCompanyIds.stream()
                    .map((String inttraCompanyId) -> {
                        return subscriptionServiceImpl.getIndividualSubscription(inttraCompanyId);
                    })
                    .filter(Objects::nonNull)
                    .flatMap((List<Subscription> subscriptionLists) -> subscriptionLists.stream())
                    .collect(Collectors.toList());
        }
        return subscriptions;
    }

    private List<ScheduleExportRequest> buildScheduleExportRequests(List<Subscription> subscriptions) {
        subscriptions.stream().map((Subscription subscription) -> {
            return buildScheduleExportRequest(subscription);
        }).filter(Objects::nonNull).collect(Collectors.toList());
        return null;
    }

    private ScheduleExportRequest buildScheduleExportRequest(Subscription subscription) {
        return null;
    }
}

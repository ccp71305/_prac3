package com.inttra.mercury.oceanschedules.process.outbound.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;
import com.inttra.mercury.oceanschedules.process.outbound.preference.FutureDepartureDatePreference;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OS_OUTBOUND_CARRIERS;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;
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

@Slf4j
public class ExportService implements Serializable {

    private SparkConf sparkConf;
    private OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;
    private final SubscriptionServiceImpl subscriptionServiceImpl;
    private static final StructType SPARK_PORT_PAIR_STRUCT = Encoders.bean(SparkPortPairSchedule.class).schema();
    private static final String BACK_SLASH = "/";
    private static final String STAR = "*";

    @Inject
    public ExportService(OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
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
        FutureDepartureDatePreference preference = new FutureDepartureDatePreference(new ScheduleExportSummary(scheduleExportRequests.get(0)));
        Predicate<SparkPortPairSchedule> predicate = preference.getExportPreferenceFilter();
        JavaSparkContext jsc = JavaSparkContext.fromSparkContext(SparkContext.getOrCreate(sparkConf));
        SparkSession spark = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate();
        Dataset<Row> outboundPortPairs = spark.read().schema(SPARK_PORT_PAIR_STRUCT).json(fileName);
        Broadcast<Predicate<SparkPortPairSchedule>> predicateBroadcast = jsc.broadcast(predicate);
        Function createSparkPortPairSchedule = (Function<Row, SparkPortPairSchedule>) row -> {
            SparkPortPairSchedule portPair = setSparkPortPairSchedule(row);
            boolean withinPreferences = predicateBroadcast.value().test(portPair);
            if (withinPreferences) {
                return portPair;
            } else {
                return null;
            }
        };
        JavaRDD<Row> javaRDD = outboundPortPairs.javaRDD();
        System.out.println("count of total port pairs - " + javaRDD.count());
        JavaRDD<SparkPortPairSchedule> sparkPortPairScheduleJavaRDD = javaRDD.map(createSparkPortPairSchedule).filter(Objects::nonNull);
        System.out.println("count of filtered port pairs - " + sparkPortPairScheduleJavaRDD.count());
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
        return subscriptions.stream().map((Subscription subscription) -> {
            return buildScheduleExportRequest(subscription);
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private ScheduleExportRequest buildScheduleExportRequest(Subscription subscription) {
        if (subscription == null) {
            return null;
        }
        Map<String, String> preferencesMap = subscription.getPreferences();
        if (preferencesMap != null && preferencesMap.containsKey(OS_OUTBOUND_CARRIERS.getName())) {
            List<String> outBoundCarriers = DataFormatter.extractCommaSeparatedValueFromMap(preferencesMap, OS_OUTBOUND_CARRIERS.getName());
        }
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        return scheduleExportRequest;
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
}

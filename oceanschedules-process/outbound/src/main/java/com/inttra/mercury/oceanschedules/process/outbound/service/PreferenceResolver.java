package com.inttra.mercury.oceanschedules.process.outbound.service;

import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Condition;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.TargetType;
import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_SHORTENED_SCHEDULE_ID;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_SINGLE_VOYAGE_NUMBER_ONLY;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_EXCLUDED_CARRIERS;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_EXPORT_DAY_OF_THE_WEEK;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_EXPORT_TIME_TABLE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_ARRIVAL_DATE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_DEPARTURE_DATE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_DEPARTURE_DATE_WEEKS_OUT;
import com.inttra.mercury.oceanschedules.process.outbound.preference.PortCombination;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.LogContext;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.model.ExportTimeTable.daily;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.model.ExportTimeTable.weekly;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 *
 *
 */
public class PreferenceResolver implements Serializable {

    public Set<ScheduleExportSummary> buildScheduleExportSummaries(String scac, Set<Subscription> subscriptions, String processDate) {
        return subscriptions.stream().map((Subscription subscription) -> {
            return buildScheduleExportSummary(scac, subscription, processDate);
        }).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    public ScheduleExportSummary buildScheduleExportSummary(String scac, Subscription subscription, String processDate) {
        if (subscription == null || processDate == null || scac == null) {
            return null;
        }
        Map<String, String> preferencesMap = subscription.getPreferences();
        if (preferencesMap == null || !isRequiredProcessDay(preferencesMap, processDate)) {
            return null;
        }
        Set<String> excludedCarriers = null;
        if (preferencesMap.containsKey(OSOB_EXCLUDED_CARRIERS.getName())) {
            excludedCarriers = DataFormatter.extractCommaSeparatedValueFromMap(preferencesMap, OSOB_EXCLUDED_CARRIERS.getName());
            if (excludedCarriers != null && !excludedCarriers.isEmpty()) {
                String excludedCarrierFound = excludedCarriers.stream().filter((outBoundCarrier) -> scac.equalsIgnoreCase(outBoundCarrier)).findFirst().
                        orElse(null);
                if (excludedCarrierFound != null) {
                    return null;
                }
            }
        }
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(
                populateScheduleExportRequest(excludedCarriers, preferencesMap, processDate, subscription));
        scheduleExportSummary.setLogContext(buildLogContext(subscription, scac));
        scheduleExportSummary.setExportStartTime(ZonedDateTime.now());
        return scheduleExportSummary;
    }

    private LogContext buildLogContext(Subscription subscription, String scac) {
        LogContext logContext = new LogContext();
        logContext.setInttraCompanyId(subscription.getInttraCompanyId().toString());
        logContext.setScac(scac);
        logContext.setWorkflowId(UUID.randomUUID().toString());
        return logContext;
    }

    private ScheduleExportRequest populateScheduleExportRequest(Set<String> excludedCarriers, Map<String, String> preferencesMap, String processDate,
            Subscription subscription) {
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        scheduleExportRequest.setScheduleProcessingStartTime(LocalDateTime.parse(processDate, DataFormatter.getExportPreferenceDateTimeFormatter()));
        scheduleExportRequest.setExcludeCarrierScacs(excludedCarriers);
        scheduleExportRequest.setAcceptFutureDepartureDate(DataFormatter.extractBooleanValue(preferencesMap, OSOB_FUTURE_DEPARTURE_DATE.getName()));
        if (preferencesMap.containsKey(OSOB_FUTURE_DEPARTURE_DATE_WEEKS_OUT.getName())) {
            String weeksOut = preferencesMap.get(OSOB_FUTURE_DEPARTURE_DATE_WEEKS_OUT.getName());
            if (weeksOut == null) {
                scheduleExportRequest.setFutureDepartureDateWeeksOut(0);
            } else {
                scheduleExportRequest.setFutureDepartureDateWeeksOut(Integer.parseInt(weeksOut));
            }
        } else {
            scheduleExportRequest.setFutureDepartureDateWeeksOut(0);
        }
        scheduleExportRequest.setAcceptFutureArrivalDate(DataFormatter.extractBooleanValue(preferencesMap, OSOB_FUTURE_ARRIVAL_DATE.getName()));
        scheduleExportRequest.setAcceptSingleVoyageNumber(DataFormatter.extractBooleanValue(preferencesMap, OSOB_ACCEPT_SINGLE_VOYAGE_NUMBER_ONLY.getName()));
        scheduleExportRequest.setAcceptOnlyShortenedScheduleIds(DataFormatter.extractBooleanValue(preferencesMap, OSOB_ACCEPT_SHORTENED_SCHEDULE_ID.getName()));
        scheduleExportRequest.setIncludePortCombinations(extractAllowedPortCombinations(subscription.getConditions()));
        return scheduleExportRequest;
    }

    /*
     *
     * NOTE: TargetType.PORT_OF_LOAD needs to be replaced with a proper target type
     * defined in subscription conditions such as PORT_COMBINATION
     *
     */
    private Set<PortCombination> extractAllowedPortCombinations(List<Condition> conditions) {
        if (conditions != null) {
            Condition portPairCondition = conditions.stream()
                    .filter((Condition condition) -> condition.getTargetType().equals(TargetType.PORT_OF_LOAD)).findFirst().orElse(null);
            if (portPairCondition != null) {
                return DataFormatter.extractCommaSeparatedPortCombinations(portPairCondition.getValues());
            }
        }
        return null;
    }

    private boolean isRequiredProcessDay(Map<String, String> preferencesMap, String processDate) {
        if (preferencesMap.containsKey(OSOB_EXPORT_TIME_TABLE.getName())) {
            String exportTimeTable = preferencesMap.get(OSOB_EXPORT_TIME_TABLE.getName());
            if (exportTimeTable == null) {
                return false;
            }
            exportTimeTable = exportTimeTable.toLowerCase();
            if (daily.toString().equals(exportTimeTable)) {
                return true;
            } else if (weekly.toString().equals(exportTimeTable)) {
                if (preferencesMap.containsKey(OSOB_EXPORT_DAY_OF_THE_WEEK.getName())) {
                    String dayOfWeekPreference = preferencesMap.get(OSOB_EXPORT_DAY_OF_THE_WEEK.getName());
                    ZonedDateTime parsedDate = ZonedDateTime.parse(processDate, DataFormatter.getExportPreferenceDateTimeFormatter());
                    DayOfWeek parsedDayOfWeek = parsedDate.getDayOfWeek();
                    if (dayOfWeekPreference.equalsIgnoreCase(parsedDayOfWeek.toString())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}

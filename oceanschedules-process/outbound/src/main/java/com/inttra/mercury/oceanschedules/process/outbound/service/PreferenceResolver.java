package com.inttra.mercury.oceanschedules.process.outbound.service;

import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Condition;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;

import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_SHORTENED_SCHEDULE_ID;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_SINGLE_VOYAGE_NUMBER_ONLY;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_ARRIVAL_DATE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_DEPARTURE_DATE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_DEPARTURE_DATE_WEEKS_OUT;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OS_OUTBOUND_CARRIERS;

import com.inttra.mercury.oceanschedules.process.outbound.preference.PortCombination;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 *
 */
public class PreferenceResolver implements Serializable {

    public Set<ScheduleExportRequest> buildScheduleExportRequests(String scac, Set<Subscription> subscriptions, String processDate) {
        return subscriptions.stream().map((Subscription subscription) -> {
            return buildScheduleExportRequest(scac, subscription, processDate);
        }).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    public ScheduleExportRequest buildScheduleExportRequest(String scac, Subscription subscription, String processDate) {
        if (subscription == null) {
            return null;
        }
        Map<String, String> preferencesMap = subscription.getPreferences();
        List<Condition> conditions = subscription.getConditions();
        if (preferencesMap != null && preferencesMap.containsKey(OS_OUTBOUND_CARRIERS.getName())) {
            Set<String> outBoundCarriers = DataFormatter.extractCommaSeparatedValueFromMap(preferencesMap, OS_OUTBOUND_CARRIERS.getName());
            if (outBoundCarriers != null && !outBoundCarriers.isEmpty()) {
                String carrierFound = outBoundCarriers.stream().filter((outBoundCarrier) -> scac.equalsIgnoreCase(outBoundCarrier)).findFirst().orElse(null);
                if (carrierFound != null) {
                    return populateScheduleExportRequest(outBoundCarriers, preferencesMap, processDate);
                }
            }
        }
        return null;
    }

    private ScheduleExportRequest populateScheduleExportRequest(Set<String> outBoundCarriers, Map<String, String> preferencesMap, String processDate) {
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        scheduleExportRequest.setScheduleProcessingStartTime(LocalDateTime.parse(processDate, DataFormatter.getExportPreferenceDateTimeFormatter()));
        scheduleExportRequest.setIncludeCarrierScacs(outBoundCarriers);
        scheduleExportRequest.setIncludePortCombinations(extractAllowedPortCombinations(conditions));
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
        scheduleExportRequest.setAcceptSingleVoyageNumber(DataFormatter.extractBooleanValue(preferencesMap, OSOB_ACCEPT_SINGLE_VOYAGE_NUMBER_ONLY.
                getName()));
        scheduleExportRequest.setAcceptOnlyShortenedScheduleIds(DataFormatter.extractBooleanValue(preferencesMap, OSOB_ACCEPT_SHORTENED_SCHEDULE_ID.
                getName()));
        return scheduleExportRequest;
    }

    private Set<PortCombination> extractAllowedPortCombinations(List<Condition> conditions) {

        return null;
    }
}

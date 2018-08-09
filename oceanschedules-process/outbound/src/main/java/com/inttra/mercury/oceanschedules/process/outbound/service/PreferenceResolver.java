package com.inttra.mercury.oceanschedules.process.outbound.service;

import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Condition;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_SHORTENED_SCHEDULE_ID;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_SINGLE_VOYAGE_NUMBER_ONLY;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_EXCLUDED_CARRIERS;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_ARRIVAL_DATE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_DEPARTURE_DATE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_DEPARTURE_DATE_WEEKS_OUT;
import com.inttra.mercury.oceanschedules.process.outbound.preference.PortCombination;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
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
        if (subscription == null || processDate == null || scac == null) {
            return null;
        }
        Map<String, String> preferencesMap = subscription.getPreferences();
        if (preferencesMap == null || !isRequiredProcessDay(preferencesMap)) {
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
        return populateScheduleExportRequest(excludedCarriers, preferencesMap, processDate);
    }

    private ScheduleExportRequest populateScheduleExportRequest(Set<String> excludedCarriers, Map<String, String> preferencesMap, String processDate) {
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
        return scheduleExportRequest;
    }

    private Set<PortCombination> extractAllowedPortCombinations(List<Condition> conditions) {

        return null;
    }

    private boolean isRequiredProcessDay(Map<String, String> preferencesMap) {
        //daily/weekly and correct day = true
        //else false
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
}

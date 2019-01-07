package com.inttra.mercury.oceanschedules.process.outbound.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Action;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Condition;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.TargetType;
import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;
import com.inttra.mercury.oceanschedules.process.outbound.preference.PortCombination;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.LogContext;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;

import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_ALIAS;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_SHORTENED_SCHEDULE_ID;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_SINGLE_VOYAGE_NUMBER_ONLY;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_CUSTOM_ADAPTER;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_EXCLUDED_CARRIERS;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_EXPORT_DAY_OF_THE_WEEK;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_EXPORT_TIME_TABLE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_ARRIVAL_DATE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_DEPARTURE_DATE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_DEPARTURE_DATE_WEEKS_OUT;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_RECEIVE_DELTA_SCHEDULES;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_TRANSACTIONS_PER_FILE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_ESTIMATED_DATE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.model.ExportTimeTable.daily;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.model.ExportTimeTable.weekly;

/**
 *
 *
 */
@Slf4j
public class PreferenceResolver implements Serializable {
    private final InformationLogger informationLogger;

    @Inject
    public PreferenceResolver(InformationLogger informationLogger) {
        this.informationLogger = informationLogger;
    }

    public Set<ScheduleExportSummary> buildScheduleExportSummaries(String scac, Set<Subscription> subscriptions, String processDate) {
        return subscriptions.stream()
                .map((Subscription subscription) -> buildScheduleExportSummary(scac, subscription, processDate))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    public ScheduleExportSummary buildScheduleExportSummary(String scac, Subscription subscription, String processDate) {
        if (subscription == null || processDate == null || scac == null) {
            return null;
        }
        Map<String, String> preferencesMap = subscription.getPreferences();
        if (preferencesMap == null || preferencesMap.isEmpty() || !isRequiredProcessDay(subscription, preferencesMap, processDate)) {
            return null;
        }
        Set<String> excludedCarriers = DataFormatter.extractCommaSeparatedValueFromMap(preferencesMap, OSOB_EXCLUDED_CARRIERS.getName());
        if (excludeCurrentCarrier(excludedCarriers, scac)) {
            return null;
        }
        String integrationProfileFormatId = resolveIntegrationProfileFormatId(subscription);
        if (integrationProfileFormatId == null) {
            return null;
        }
        ScheduleExportSummary scheduleExportSummary = new ScheduleExportSummary(
                populateScheduleExportRequest(excludedCarriers, preferencesMap, processDate, subscription));
        scheduleExportSummary.setLogContext(buildLogContext(subscription, scac));
        scheduleExportSummary.setExportStartTime(ZonedDateTime.now(ZoneId.of("UTC")));
        scheduleExportSummary.setIntegrationProfileFormatId(integrationProfileFormatId);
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
        scheduleExportRequest.setFutureDepartureDateWeeksOut(DataFormatter.extractWeeksOut(preferencesMap, OSOB_FUTURE_DEPARTURE_DATE_WEEKS_OUT.getName(), informationLogger));
        scheduleExportRequest.setAcceptFutureArrivalDate(DataFormatter.extractBooleanValue(preferencesMap, OSOB_FUTURE_ARRIVAL_DATE.getName()));
        scheduleExportRequest.setAcceptSingleVoyageNumber(DataFormatter.extractBooleanValue(preferencesMap, OSOB_ACCEPT_SINGLE_VOYAGE_NUMBER_ONLY.getName()));
        scheduleExportRequest.setAcceptOnlyShortenedScheduleIds(DataFormatter.extractBooleanValue(preferencesMap, OSOB_ACCEPT_SHORTENED_SCHEDULE_ID.getName()));
        scheduleExportRequest.setIncludePortCombinations(extractAllowedPortCombinations(subscription.getConditions()));
        scheduleExportRequest.setReceiveDeltaSchedules(DataFormatter.extractBooleanValue(preferencesMap, OSOB_RECEIVE_DELTA_SCHEDULES.getName()));
        scheduleExportRequest.setTransactionsPerFile(DataFormatter.extractTransactionsPerFile(preferencesMap, OSOB_TRANSACTIONS_PER_FILE.getName(), informationLogger));
        scheduleExportRequest.setAcceptAlias(DataFormatter.extractBooleanValue(preferencesMap, OSOB_ACCEPT_ALIAS.getName()));
        scheduleExportRequest.setAcceptEstimatedDate(DataFormatter.extractBooleanValue(preferencesMap, OSOB_ACCEPT_ESTIMATED_DATE.getName()));
        scheduleExportRequest.setCustomAdapter(DataFormatter.extractCustomAdapter(preferencesMap, OSOB_CUSTOM_ADAPTER.getName()));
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
                    .filter((Condition condition) -> condition.getTargetType().equals(TargetType.PORT_PAIR_COMBINATION)).findFirst().orElse(null);
            if (portPairCondition != null) {
                return DataFormatter.extractCommaSeparatedPortCombinations(portPairCondition.getValues());
            }
        }
        return null;
    }

    private boolean isRequiredProcessDay(Subscription subscription, Map<String, String> preferencesMap, String processDate) {
        Integer inttraCompanyId = subscription.getInttraCompanyId();
        String exportTimeTablePreference = OSOB_EXPORT_TIME_TABLE.getName();
        String exportTimeTableValue = preferencesMap.get(exportTimeTablePreference);
        if (!Strings.isNullOrEmpty(exportTimeTableValue)) {
            exportTimeTableValue = exportTimeTableValue.toLowerCase();
            if (daily.toString().equals(exportTimeTableValue)) {
                return true;
            } else if (weekly.toString().equals(exportTimeTableValue)) {
                Boolean delta = DataFormatter.extractBooleanValue(preferencesMap, OSOB_RECEIVE_DELTA_SCHEDULES.getName());
                if (delta == null || !delta) {
                    String dayOfWeekPreference = preferencesMap.get(OSOB_EXPORT_DAY_OF_THE_WEEK.getName());
                    if (!Strings.isNullOrEmpty(dayOfWeekPreference)) {
                        LocalDate parsedDate = LocalDate.parse(processDate, DataFormatter.getExportPreferenceDateTimeFormatter());
                        DayOfWeek parsedDayOfWeek = parsedDate.getDayOfWeek();
                        if (dayOfWeekPreference.equalsIgnoreCase(parsedDayOfWeek.toString())) {
                            return true;
                        } else {
                            informationLogger.addInfoLog(String.format("Delta Outbound does not need to be processed for Company %s today", inttraCompanyId));
                        }
                    } else {
                        informationLogger.addErrorLog(String.format("Missing preference %s for Company %s", OSOB_EXPORT_DAY_OF_THE_WEEK.getName(), inttraCompanyId));
                    }
                } else {
                    informationLogger.addErrorLog(String.format("Invalid preferences for Company %s. Cannot have delta exports on a weekly basis", inttraCompanyId));
                }
            } else {
                informationLogger.addErrorLog(String.format("Unknown preference value '%s' for preference %s, for Company %s", exportTimeTableValue, exportTimeTablePreference, inttraCompanyId));
            }
        } else {
            informationLogger.addErrorLog(String.format("Missing preference %s for Company %s", exportTimeTablePreference, inttraCompanyId));
        }
        return false;
    }

    private String resolveIntegrationProfileFormatId(Subscription subscription) {
        List<Action> actions = subscription.getActions();
        if (actions != null && actions.size() > 0) {
            if (actions.size() > 1) {
                informationLogger.addWarnLog(String.format("More than 1 Integration Profile Formats Found for Company %s. Select first Integration Profile Format", subscription.getInttraCompanyId()));
            }
            String refId = actions.get(0).getRefId();
            if (!Strings.isNullOrEmpty(refId)) {
                return refId;
            } else {
                informationLogger.addErrorLog(String.format("Integration Profile Format was missing for Company %s. Select first Integration Profile Format", subscription.getInttraCompanyId()));
            }
        } else {
            informationLogger.addErrorLog(String.format("OS Preferences for Company %s is missing Actions element", subscription.getInttraCompanyId()));
        }
        return null;
    }

    private boolean excludeCurrentCarrier(Set<String> excludedCarriers, String scac) {
        if (excludedCarriers != null && !excludedCarriers.isEmpty()) {
            String excludedCarrierFound = excludedCarriers.stream()
                    .filter(scac::equalsIgnoreCase)
                    .findFirst()
                    .orElse(null);
            return excludedCarrierFound != null;
        }
        return false;
    }
}

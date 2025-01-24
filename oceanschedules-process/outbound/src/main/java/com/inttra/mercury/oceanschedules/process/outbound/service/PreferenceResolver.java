package com.inttra.mercury.oceanschedules.process.outbound.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Action;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.ActionType;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Condition;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.TargetType;
import com.inttra.mercury.oceanschedules.process.outbound.formatter.DataFormatter;
import com.inttra.mercury.oceanschedules.process.outbound.preference.PortCombination;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.LogContext;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import com.inttra.mercury.oceanschedules.process.outbound.service.adapters.ExportAdapterFactory;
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
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_ALIAS;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_ESTIMATED_DATE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_SHORTENED_SCHEDULE_ID;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_SINGLE_VOYAGE_NUMBER_ONLY;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_CUSTOM_ADAPTER;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_DESTINATION_PORT_TYPE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_EXCLUDED_CARRIERS;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_EXPORT_DAY_OF_THE_WEEK;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_EXPORT_TIME_TABLE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_ARRIVAL_DATE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_DEPARTURE_DATE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_FUTURE_DEPARTURE_DATE_WEEKS_OUT;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_LOAD_PORT_TYPE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_RECEIVE_DELTA_SCHEDULES;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_TRANSACTIONS_PER_FILE;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ALLOW_BB_RR;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.model.ExportTimeTable.daily;
import static com.inttra.mercury.oceanschedules.process.outbound.preference.model.ExportTimeTable.weekly;

/**
 *
 */
@Slf4j
public class PreferenceResolver implements Serializable {
    private final InformationLogger informationLogger;
    private final ExportAdapterFactory exportAdapterFactory;

    @Inject
    public PreferenceResolver(InformationLogger informationLogger, ExportAdapterFactory exportAdapterFactory) {
        this.informationLogger = informationLogger;
        this.exportAdapterFactory = exportAdapterFactory;
    }

    public Set<ScheduleExportSummary> buildScheduleExportSummaries(String scac, Set<Subscription> subscriptions, String processDate, String rootWorkflowId) {
        return subscriptions.stream()
                .map((Subscription subscription) -> buildScheduleExportSummary(scac, subscription, processDate, rootWorkflowId))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    public ScheduleExportSummary buildScheduleExportSummary(String scac, Subscription subscription, String processDate, String rootWorkflowId) {
        if (subscription == null || processDate == null || scac == null) {
            return null;
        }
        Map<String, String> preferencesMap = subscription.getPreferences();
        if (preferencesMap == null || preferencesMap.isEmpty() || !isRequiredProcessDay(subscription, preferencesMap, processDate)) {
            return null;
        }
        String exportAdapterName =  preferencesMap.get(OSOB_CUSTOM_ADAPTER.getName());
        if (!exportAdapterFactory.isValidAdapter(exportAdapterName)) {
            informationLogger.addErrorLog(String.format("%s - Subscription has invalid Export Adapter %s .", subscription.getInttraCompanyId(), exportAdapterName));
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
        scheduleExportSummary.setLogContext(buildLogContext(subscription, scac, rootWorkflowId));
        scheduleExportSummary.setExportStartTime(ZonedDateTime.now(ZoneId.of("UTC")));
        scheduleExportSummary.setIntegrationProfileFormatId(integrationProfileFormatId);
        return scheduleExportSummary;
    }

    private LogContext buildLogContext(Subscription subscription, String scac, String rootWorkflowId) {
        LogContext logContext = new LogContext();
        logContext.setInttraCompanyId(subscription.getInttraCompanyId().toString());
        logContext.setScac(scac);
        logContext.setRootWorkflowId(rootWorkflowId);
        return logContext;
    }

    private ScheduleExportRequest populateScheduleExportRequest(Set<String> excludedCarriers, Map<String, String> preferencesMap, String processDate,
                                                                Subscription subscription) {
        ScheduleExportRequest scheduleExportRequest = new ScheduleExportRequest();
        scheduleExportRequest.setScheduleProcessingStartTime(LocalDateTime.parse(processDate, DataFormatter.getExportPreferenceDateTimeFormatter()));
        scheduleExportRequest.setExcludeCarrierScacs(excludedCarriers);
        scheduleExportRequest.setAcceptFutureDepartureDate(DataFormatter.extractBooleanValue(preferencesMap, OSOB_FUTURE_DEPARTURE_DATE.getName()));
        scheduleExportRequest.setFutureDepartureDateWeeksOut(DataFormatter.extractWeeksOut(preferencesMap, OSOB_FUTURE_DEPARTURE_DATE_WEEKS_OUT.getName(), informationLogger, subscription.getInttraCompanyId()));
        scheduleExportRequest.setAcceptFutureArrivalDate(DataFormatter.extractBooleanValue(preferencesMap, OSOB_FUTURE_ARRIVAL_DATE.getName()));
        scheduleExportRequest.setAcceptSingleVoyageNumber(DataFormatter.extractBooleanValue(preferencesMap, OSOB_ACCEPT_SINGLE_VOYAGE_NUMBER_ONLY.getName()));
        scheduleExportRequest.setAcceptOnlyShortenedScheduleIds(DataFormatter.extractBooleanValue(preferencesMap, OSOB_ACCEPT_SHORTENED_SCHEDULE_ID.getName()));
        scheduleExportRequest.setIncludePortCombinations(extractAllowedPortCombinations(subscription.getConditions()));
        scheduleExportRequest.setReceiveDeltaSchedules(DataFormatter.extractBooleanValue(preferencesMap, OSOB_RECEIVE_DELTA_SCHEDULES.getName()));
        scheduleExportRequest.setTransactionsPerFile(DataFormatter.extractTransactionsPerFile(preferencesMap, OSOB_TRANSACTIONS_PER_FILE.getName(), informationLogger, subscription.getInttraCompanyId()));
        scheduleExportRequest.setAcceptAlias(DataFormatter.extractBooleanValue(preferencesMap, OSOB_ACCEPT_ALIAS.getName()));
        scheduleExportRequest.setAcceptEstimatedDate(DataFormatter.extractBooleanValue(preferencesMap, OSOB_ACCEPT_ESTIMATED_DATE.getName()));
        scheduleExportRequest.setCustomAdapter(preferencesMap.get(OSOB_CUSTOM_ADAPTER.getName()));
        scheduleExportRequest.setIncludedLoadPortTypes(DataFormatter.stringToSet(preferencesMap, OSOB_LOAD_PORT_TYPE.getName()));
        scheduleExportRequest.setIncludedDestinationPortTypes(DataFormatter.stringToSet(preferencesMap, OSOB_DESTINATION_PORT_TYPE.getName()));
        scheduleExportRequest.setIncludeRoroBb(DataFormatter.extractBooleanValue(preferencesMap, OSOB_ALLOW_BB_RR.getName()));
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
                            informationLogger.addInfoLog(String.format("%s - Delta Day OF Week %s does not match today", inttraCompanyId, dayOfWeekPreference));
                        }
                    } else {
                        informationLogger.addErrorLog(String.format("%s - Missing preference %s ", inttraCompanyId, OSOB_EXPORT_DAY_OF_THE_WEEK.getName()));
                    }
                } else {
                    informationLogger.addErrorLog(String.format("%s - %s cannot be set to true when %s is set to %s", inttraCompanyId, OSOB_RECEIVE_DELTA_SCHEDULES.getName(), OSOB_EXPORT_TIME_TABLE.getName(), weekly.toString()));
                }
            } else {
                informationLogger.addErrorLog(String.format("%s - Unknown preference value '%s' for preference %s", inttraCompanyId, exportTimeTableValue, exportTimeTablePreference));
            }
        } else {
            informationLogger.addErrorLog(String.format("%s - Missing preference %s", inttraCompanyId, exportTimeTablePreference));
        }
        return false;
    }

    private String resolveIntegrationProfileFormatId(Subscription subscription) {
        String inttraCompanyId = subscription.getInttraCompanyId().toString();
        List<Action> actions = subscription.getActions();
        if (actions != null && actions.size() > 0) {
            Action action = actions.get(0);
            String refId = action.getRefId();
            String actionType = action.getActionType();

            if (actions.size() > 1) {
                informationLogger.addWarnLog(String.format("%s - Found more than 1 Integration Profile Formats. Using first value %s", inttraCompanyId, refId));
            }
            if (!Strings.isNullOrEmpty(actionType) && ActionType.EDI.name().equalsIgnoreCase(actionType)) {
                if (!Strings.isNullOrEmpty(refId)) {
                    return refId;
                } else {
                    informationLogger.addErrorLog(String.format("%s - Integration Profile Format is missing.", inttraCompanyId));
                }
            } else {
                informationLogger.addErrorLog(String.format("%s - OS Preferences has an invalid or missing action type %s", inttraCompanyId, actionType));
            }
        } else {
            informationLogger.addErrorLog(String.format("%s - OS Preferences is missing a list of Actions", inttraCompanyId));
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

package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.networkservices.alias.AliasServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.alias.model.Alias;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.LogContext;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.ScheduleExportRequest;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.Optional;
import java.util.function.Predicate;

import static com.inttra.mercury.oceanschedules.process.outbound.preference.OceanSchedulesOutboundPreference.OSOB_ACCEPT_ALIAS;

@Slf4j
public class AliasPreference implements ExportPreference<SparkPortPairSchedule, ScheduleExportSummary>, Serializable {

    private static final String EXPORT_PREFERENCE_NAME = OSOB_ACCEPT_ALIAS.getName();
    private final ScheduleExportRequest scheduleExportRequest;
    private final LogContext logContext;
    private final AliasServiceImpl aliasServiceImpl;
    private static String alias;

    public AliasPreference(ScheduleExportSummary scheduleExportSummary, AliasServiceImpl aliasServiceImpl) {
        this.scheduleExportRequest = scheduleExportSummary.getScheduleExportRequest();
        this.logContext = scheduleExportSummary.getLogContext();
        this.aliasServiceImpl = aliasServiceImpl;
        alias = resolveAlias(scheduleExportRequest);
    }

    @Override
    public final Predicate<SparkPortPairSchedule> getExportPreferenceFilter() {
        return (Serializable & Predicate<SparkPortPairSchedule>) (SparkPortPairSchedule schedulePortPair) -> checkHasAlias(schedulePortPair);
    }

    private String resolveAlias(ScheduleExportRequest scheduleExportRequest) {
        Boolean acceptAlias = scheduleExportRequest.getAcceptAlias();
        if (acceptAlias != null && acceptAlias) {
            Optional<Alias> aliasOptional = aliasServiceImpl.findAlias(1, 1);
            if (aliasOptional.isPresent()) {
                Alias alias = aliasOptional.get();
                return alias.getAlias();
            }
        }
        return null;
    }

    private boolean checkHasAlias(SparkPortPairSchedule sparkPortPairSchedule) {
        if (alias == null) {
            return true;
        } else if (!alias.isEmpty()) {
            sparkPortPairSchedule.setScacCode(alias);
            return true;
        } else {
            log.info("Alias is empty");
            reportFilteredSchedulePortPair(logContext, EXPORT_PREFERENCE_NAME, sparkPortPairSchedule.getHashString());
            return false;
        }
    }
}

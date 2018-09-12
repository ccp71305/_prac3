package com.inttra.mercury.oceanschedules.process.outbound.preference;

import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.networkservices.alias.AliasServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.alias.model.Alias;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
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
    private final NetworkParticipantServiceImpl networkParticipantServiceImpl;
    private static String alias;

    public AliasPreference(ScheduleExportSummary scheduleExportSummary,
                           AliasServiceImpl aliasServiceImpl,
                           NetworkParticipantServiceImpl networkParticipantServiceImpl) {
        this.scheduleExportRequest = scheduleExportSummary.getScheduleExportRequest();
        this.logContext = scheduleExportSummary.getLogContext();
        this.aliasServiceImpl = aliasServiceImpl;
        this.networkParticipantServiceImpl = networkParticipantServiceImpl;
        alias = resolveAlias(scheduleExportSummary);
    }

    @Override
    public final Predicate<SparkPortPairSchedule> getExportPreferenceFilter() {
        return (Serializable & Predicate<SparkPortPairSchedule>) (SparkPortPairSchedule schedulePortPair) -> checkHasAlias(schedulePortPair);
    }

    private String resolveAlias(ScheduleExportSummary scheduleExportSummary) {
        Boolean acceptAlias = scheduleExportSummary.getScheduleExportRequest().getAcceptAlias();
        if (acceptAlias != null && acceptAlias) {
            Integer participantId = extractParticipantId(scheduleExportSummary.getLogContext().getScac());
            Integer ownerId = extractOwnerId(scheduleExportSummary.getLogContext().getInttraCompanyId());
            if (participantId != null && ownerId != null) {
                Optional<Alias> aliasOptional = aliasServiceImpl.findAlias(participantId, ownerId);
                if (aliasOptional.isPresent()) {
                    Alias alias = aliasOptional.get();
                    return alias.getAlias();
                }
            }
            log.info("Alias requested but cannot be resolved");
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
            return true;
        }
    }

    private Integer extractParticipantId(String scac) {
        Optional<NetworkParticipant> networkParticipantScacOptional = networkParticipantServiceImpl.getByScacCode(scac);
        if (networkParticipantScacOptional.isPresent()) {
            return networkParticipantScacOptional.get().getId();
        }
        log.info("No Network Participant found for given scac");
        return null;
    }

    private Integer extractOwnerId(String inttraCompanyId) {
        Optional<NetworkParticipant> networkParticipantInttraCompanyIdOptional = networkParticipantServiceImpl.getByInttraCompanyId(inttraCompanyId);
        if (networkParticipantInttraCompanyIdOptional.isPresent()) {
            return networkParticipantInttraCompanyIdOptional.get().getId();
        }
        log.info("No Network Participant found for given inttra company id");
        return null;
    }
}

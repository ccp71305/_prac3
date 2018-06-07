package com.inttra.mercury.oceanschedules.enrichment.type;

import com.inttra.mercury.oceanschedules.rto.CutoffOffset;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.PersistenceException;

/**
 * This class holds common logic for enriching cutoff offset terminal data for carrier schedules
 *
 */
@Slf4j
public class CutoffOffsetTerminalEnricher {

    public static void applyCutOffOffsetTerminal(CutoffOffsetService cutoffOffsetService,
            List<Schedule> scheduleData) {
        if (scheduleData != null) {
            for (Schedule schedule : scheduleData) {
                if (schedule != null) {
                    try {
                        Optional<CutoffOffset> cutoffOffsetOptional = cutoffOffsetService.
                                getByScacAndLocation(schedule.getScac(), schedule.getOriginUnloc());
                        cutoffOffsetOptional.ifPresent((CutoffOffset cutoffOffset) ->
                                setEstimatedTerminalCutoffOffset(schedule, cutoffOffset));
                    } catch (PersistenceException pe) {
                        log.error("Database connectivity error", pe);
                        return;
                    }
                }
            }
        }
    }

    private static void setEstimatedTerminalCutoffOffset(Schedule schedule,
            CutoffOffset cutOffOffset) {
        ZonedDateTime originDepartureDate = schedule.getOriginDepartureDate();
        int terminalCutoffOffset = cutOffOffset.getTerminalCutoffOffset();
        if (originDepartureDate != null) {
            schedule.setEstimatedTerminalCutoff(originDepartureDate.minusDays(
                    terminalCutoffOffset));
        }
    }

}

package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.MockUpBase;
import com.inttra.mercury.oceanschedules.rto.CutoffOffset;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import mockit.Mock;
import mockit.MockUp;

/**
 * handles initialization of mock ups for the
 * HamburgSudScheduleEnrichmentFunction test class
 */
public class HamburgSudScheduleEnrichmentFunctionMockUp extends MockUpBase {

    public void initializeConvertLegsToTransshipmentsSuccessMockUp() {
        new MockUp<HamburgSudScheduleEnrichmentFunction>() {
            @Mock
            List<TransportLeg> findTransshipments(Schedule schedule) {
                return getTransportLegs();
            }
        };
    }

    public void initializeApplyCutOffOffsetTerminalSuccessMockUp() {
        new MockUp<CutoffOffsetService>() {
            @Mock
            Optional<CutoffOffset> getByScacAndLocation(String scac, String originUnLoc) {
                return getTerminalCutOffOffset();
            }
        };

        new MockUp<HamburgSudScheduleEnrichmentFunction>() {
            @Mock
            void updateScheduleOriginsAndDepartures(List<Schedule> scheduleData) {
            }
        };
        new MockUp<HamburgSudScheduleEnrichmentFunction>() {
            @Mock
            void setEstimatedTerminalCutoffOffset(Schedule schedule, CutoffOffset cutoffOffset) {
                schedule.setEstimatedTerminalCutoff(ZonedDateTime.parse("2016-01-01T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME));
            }
        };
    }

    public List<TransportLeg> getTransportLegs() {
        List<TransportLeg> transportLegs = new ArrayList<>();
        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setTransportID("myTransportId");
        transportLegs.add(transportLeg);
        return transportLegs;
    }

    private Optional<CutoffOffset> getTerminalCutOffOffset() {
        CutoffOffset cutoffOffset = new CutoffOffset();
        cutoffOffset.setScac("scac1");
        cutoffOffset.setUnloc("myUnLocCode");
        cutoffOffset.setTerminalCutoff(2);
        return Optional.of(cutoffOffset);
    }
}

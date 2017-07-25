package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.MockUpBase;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import java.util.ArrayList;
import java.util.List;
import mockit.Mock;
import mockit.MockUp;

/**
 * handles initialization of mock ups for the
 * HamburgSudScheduleEnrichmentFunction test class
 *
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
    
    public List<TransportLeg> getTransportLegs() {
        List<TransportLeg> transportLegs = new ArrayList<>();
        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setTransportID("myTransportId");
        transportLegs.add(transportLeg);
        return transportLegs;
    }
}

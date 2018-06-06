package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.rto.CutoffOffset;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import java.util.Optional;
import mockit.Mock;
import mockit.MockUp;

/**
 * holds mock up objects for the CutoffOffsetTerminalEnricherTest class
 *
 */
public class CutoffOffsetTerminalEnricherMockUp {

    public void initializeApplyCutOffOffsetTerminalSuccessMockUp() {
        new MockUp<CutoffOffsetService>() {
            @Mock
            Optional<CutoffOffset> getByScacAndLocation(String scac, String originUnLoc) {
                return getTerminalCutOffOffset();
            }
        };
    }

    private Optional<CutoffOffset> getTerminalCutOffOffset() {
        CutoffOffset cutoffOffset = new CutoffOffset();
        cutoffOffset.setScac("scac1");
        cutoffOffset.setUnloc("myUnLocCode");
        cutoffOffset.setTerminalCutoffOffset(2);
        return Optional.of(cutoffOffset);
    }
}

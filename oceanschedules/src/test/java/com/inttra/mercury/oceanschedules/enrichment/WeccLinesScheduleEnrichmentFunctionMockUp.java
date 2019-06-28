package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.MockUpBase;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.rto.CutoffOffset;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import mockit.Mock;
import mockit.MockUp;

/**
 * holds mock ups for the WeccLinesScheduleEnrichmentFunctionTest class
 *
 */
public class WeccLinesScheduleEnrichmentFunctionMockUp extends MockUpBase {

    public void initializeApplyGeographyEnrichmentSuccessMockUp() {
        new MockUp<GeographyClient>() {
            @Mock
            Map<String, Geography> buildGeographyMap(Set<String> unLocationCodes) {
                Map<String, Geography> geographyMap = new HashMap<>();
                Geography geography = new Geography();
                geography.setUnLocode("myUnLocCode");
                geography.setCountryName("myCountryName");
                geography.setLocationName("myCityName");
                geography.setSubdivisionName("mySubdivisionName");
                geographyMap.put("myUnLocCode", geography);
                return geographyMap;
            }
        };
    }

    public void initializeApplyCutOffOffsetTerminalSuccessMockUp() {
        new MockUp<CutoffOffsetService>() {
            @Mock
            Optional<CutoffOffset> getByScacAndLocation(String scac, String originUnLoc) {
                CutoffOffset cutoffOffset = new CutoffOffset();
                cutoffOffset.setScac("scac1");
                cutoffOffset.setUnloc("myUnLocCode");
                cutoffOffset.setTerminalCutoffOffset(2);
                return Optional.of(cutoffOffset);
            }
        };
    }
}

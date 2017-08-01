package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.MockUpBase;
import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.geography.Geography;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mockit.Mock;
import mockit.MockUp;

/**
 * Handles initialization of mock ups for the
 * ElasticSearchScheduleEnrichementFunctionTest class
 *
 */
public class ElasticSearchScheduleEnrichmentFunctionMockUp extends MockUpBase {

    public void initializeApplyGeographyEnrichmentSuccessMockUp() {
        new MockUp<GeographyClient>() {
            @Mock
            Map<String, Geography> buildGeographyMap(Set<String> unLocationCodes) {
                return getGeographyMap();
            }
        };
    }
    
    private Map<String, Geography> getGeographyMap() {
        Map<String, Geography> geographyMap = new HashMap<>();
        Geography geography = new Geography();
        geography.setUnLocode("myUnLocCode");
        geography.setCountryName("myCountryName");
        geography.setLocationName("myCityName");
        geography.setSubdivisionName("mySubdivisionName");
        geographyMap.put("myUnLocCode", geography);
        return geographyMap;
    }
}

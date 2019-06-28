package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.MockUpBase;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.rto.CutoffOffset;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import mockit.Mock;
import mockit.MockUp;

/**
 * Handles initialization of mock ups for the
 * ElasticSearchScheduleEnrichementFunctionTest class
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

    public void initializeApplyCutOffOffsetTerminalSuccessMockUp() {
        new MockUp<CutoffOffsetService>() {
            @Mock
            Optional<CutoffOffset> getByScacAndLocation(String scac, String originUnLoc) {
                return getTerminalCutOffOffset();
            }
        };
        new MockUp<ElasticSearchScheduleEnrichmentFunction>() {
            @Mock
            void setEstimatedTerminalCutoffOffset(Schedule schedule, CutoffOffset cutoffOffset) {
                schedule.setEstimatedTerminalCutoff(ZonedDateTime.parse("2016-01-01T00:00:00Z", DateTimeFormatter.ISO_DATE_TIME));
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

    private Optional<CutoffOffset> getTerminalCutOffOffset() {
        CutoffOffset cutoffOffset = new CutoffOffset();
        cutoffOffset.setScac("scac1");
        cutoffOffset.setUnloc("myUnLocCode");
        cutoffOffset.setTerminalCutoffOffset(2);
        return Optional.of(cutoffOffset);
    }
}

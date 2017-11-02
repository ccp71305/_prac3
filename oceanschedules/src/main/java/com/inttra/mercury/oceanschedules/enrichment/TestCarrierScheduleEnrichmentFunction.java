package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import java.util.List;

/**
 * This class handles enrichment of test carrier schedule data
 *
 */
public class TestCarrierScheduleEnrichmentFunction implements EnrichmentFunction {

    @Override
    public void accept(List<Schedule> scheduleData, ServiceDiscoveryConfig serviceDiscoveryConfig) {
    }

}

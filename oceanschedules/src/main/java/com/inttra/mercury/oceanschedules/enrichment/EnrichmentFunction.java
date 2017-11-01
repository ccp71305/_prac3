package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Functional interface for consuming a schedule object from an external
 * resource and applying the necessary enrichment to enhance the schedule api
 * consumer's view of data
 */
@FunctionalInterface
public interface EnrichmentFunction extends BiConsumer<List<Schedule>, ServiceDiscoveryConfig> {

    @Override
    public void accept(List<Schedule> scheduleData, ServiceDiscoveryConfig serviceDiscoveryConfig);

}

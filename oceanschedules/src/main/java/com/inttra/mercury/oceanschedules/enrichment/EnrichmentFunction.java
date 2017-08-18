package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.rto.Schedule;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Functional interface for consuming a schedule object from an external
 * resource and applying the necessary enrichment to enhance the schedule api
 * consumer's view of data
 */
@FunctionalInterface
public interface EnrichmentFunction extends BiConsumer<List<Schedule>, EnrichmentParameters> {

    @Override
    public void accept(List<Schedule> scheduleData, EnrichmentParameters enrichmentParameters);

}

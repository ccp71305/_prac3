package com.inttra.mercury.kibisis.api.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.kibisis.api.model.ThingData;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.List;
import java.util.Objects;

@Slf4j
@Singleton
public final class ThingDataService {
    private final ThingDataRepository thingDataRepository;
    private final Clock clock;

    @Inject
    public ThingDataService(ThingDataRepository thingDataRepository, Clock clock) {
        this.thingDataRepository = thingDataRepository;
        this.clock = clock;
    }

    public List<ThingData> getThingData(String thingId, Integer days) {
        if (days == null || Objects.equals(days, 0)) {
            log.info("Searching ThingData for all days");
            return thingDataRepository.getAllThingData(thingId);
        } else {
            LocalDateTime from = LocalDateTime.now(clock)
                    .minus(days, ChronoUnit.DAYS);
            LocalDateTime to = LocalDateTime.now(clock);
            log.info("Searching ThingData from " + from + " to " + to);
            return thingDataRepository.getThingData(thingId, from, to);
        }
    }

    public List<ThingData> delete(String thingId) {
        return thingDataRepository.delete(thingId);
    }
}

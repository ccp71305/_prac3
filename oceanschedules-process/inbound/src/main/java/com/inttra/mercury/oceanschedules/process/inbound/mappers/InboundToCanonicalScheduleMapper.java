package com.inttra.mercury.oceanschedules.process.inbound.mappers;

import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;

import java.io.IOException;
import java.util.List;

/**
 * Interface to map string value containing JSON representation of
 * inbound schedules of type S to Canonical Schedules
 *
 * @param <S>
 */
@FunctionalInterface
public interface InboundToCanonicalScheduleMapper<S> {
    public List<CanonicalSchedule> getCanonicalSchedules(String content) throws IOException;
}

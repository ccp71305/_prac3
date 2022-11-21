package com.inttra.mercury.oceanschedules.collector.client.external;

import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;

import java.util.List;
import java.util.Set;

/**
 * Interface for mapping external responses to INTTRA schedules
 */
public interface OceanSchedulesMapper {
    public abstract List<String> getScacCodes();
    public abstract Set<InttraSchedule> getSchedules(PortPair portPair);

}

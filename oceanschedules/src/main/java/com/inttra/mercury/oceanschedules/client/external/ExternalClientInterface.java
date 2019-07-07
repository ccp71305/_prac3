package com.inttra.mercury.oceanschedules.client.external;

import com.inttra.mercury.oceanschedules.model.InttraSchedule;

import java.util.List;
import java.util.Map;

/**
 * Interface for external APIs to resolve API specific results into INTTRA Schedules (port-pairs)
 */

public interface ExternalClientInterface {
    public List<InttraSchedule> getSchedules(Map<String, Object> inputQueryParams);
}

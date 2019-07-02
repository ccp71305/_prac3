package com.inttra.mercury.oceanschedules.client.external;

import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.rto.Schedule;

import java.util.List;
import java.util.Map;

/**
 * Interface for external APIs to resolve API specific results into INTTRA Schedules (port-pairs)
 */

public interface ExternalClientInterface<T> {
    public List<Schedule> getSchedules(Map<String, Object> inputQueryParams);
    public ExternalServiceDefinition getExternalServiceDefinition();
    public T getCarrierResponse(Map<String, Object> inputQueryParams);
}

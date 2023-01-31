package com.inttra.mercury.oceanschedules.collector.client.external;

import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;

import java.util.List;

/**
 * Interface for mapping external responses to INTTRA schedules
 */
public interface OceanSchedulesMapper {
    public abstract List<String> getScacCodes();
    public abstract  List<ExternalAPIResponse> invokeExternalApi(PortPair portPair);

}

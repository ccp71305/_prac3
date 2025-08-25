package com.inttra.mercury.oceanschedules.collector.client.external;

import com.inttra.mercury.oceanschedules.collector.client.throttling.TokenBucket;
import com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;

import java.util.List;

/**
 * Interface for mapping external responses to INTTRA schedules
 */
public interface OceanSchedulesMapper {
    List<String> getScacCodes();
    List<ExternalAPIResponse> invokeExternalApi(PortPair portPair);
    TokenBucket initializeTokenBucket(ThrottlingConfig throttlingConfig);
}

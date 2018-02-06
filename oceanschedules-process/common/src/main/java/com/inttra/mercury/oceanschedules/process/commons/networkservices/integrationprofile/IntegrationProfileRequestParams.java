package com.inttra.mercury.oceanschedules.process.commons.networkservices.integrationprofile;

import com.inttra.mercury.oceanschedules.process.commons.networkservices.Status;
import lombok.Builder;
import lombok.Value;

/**
 * Request parameters to retrieve integration profile
 */
@Value
@Builder
public class IntegrationProfileRequestParams {

    private final String mtfId;
    private final String ediId;
    private final Status status;

    public boolean isActive() {
        return status == null || status == Status.Active;
    }
}

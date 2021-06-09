package com.inttra.mercury.common.networkservices.integrationprofile;

import com.inttra.mercury.common.networkservices.Status;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Value;

/**
 * Request parameters to retrieve integration profile
 */
@Value
@Builder
@EqualsAndHashCode
public class IntegrationProfileRequestParams {

    private final String mtfId;
    private final String ediId;
    private final Status status;

    public boolean isActive() {
        return status == null || status == Status.Active;
    }
}

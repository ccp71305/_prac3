package com.inttra.mercury.common.networkservices.integrationprofileformat;

import lombok.Builder;
import lombok.Value;

/**
 * Request parameters to retrieve integration profile format
 */
@Value
@Builder
public class IntegrationProfileFormatRequestParams {

    private final Integer integrationProfileId;
    private final String format;
    private final Integer formatId;
    private final String envelopeVersion;
    private final boolean active;
}

package com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model;

import lombok.Builder;
import lombok.Data;

/**
 * Request parameters to retrieve integration profile format
 */
@Data
@Builder
public class IntegrationProfileFormatRequestParams {
    private Integer integrationProfileId;
    private String format;
    private String envelopeVersion;
    private boolean active = true;
}

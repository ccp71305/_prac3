package com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class IntegrationProfileFormatList {
    private List<IntegrationProfileFormat> integrationProfileFormats;
}

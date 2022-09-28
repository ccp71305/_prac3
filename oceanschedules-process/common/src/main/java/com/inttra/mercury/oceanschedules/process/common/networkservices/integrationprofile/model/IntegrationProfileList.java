package com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class IntegrationProfileList {
    private List<IntegrationProfile> integrationProfiles;
}

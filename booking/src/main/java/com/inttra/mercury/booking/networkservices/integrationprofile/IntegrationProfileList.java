package com.inttra.mercury.booking.networkservices.integrationprofile;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class IntegrationProfileList {
    private List<IntegrationProfile> integrationProfiles;
}

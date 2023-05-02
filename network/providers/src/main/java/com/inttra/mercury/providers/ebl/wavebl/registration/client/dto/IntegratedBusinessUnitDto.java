package com.inttra.mercury.providers.ebl.wavebl.registration.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IntegratedBusinessUnitDto {
    private String thirdPartyId;	// inttraCompanyId
    private String requestToken;	// Allows Inttra to find the original request of the user
    private String businessUnitId;	//	The newly created Wave Business Unit Identifier, if there is an error this field will be empty (in case of error)
    private String domain;
}

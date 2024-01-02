package com.inttra.mercury.providers.ebl.wavebl.common.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class IntegratedBusinessUnitDto {

    @NotEmpty
    private String thirdPartyId;	// inttraCompanyId

    @NotEmpty
    private String requestToken;	// Allows Inttra to find the original request of the user

    private String businessUnitId;	//	The newly created Wave Business Unit Identifier, if there is an error this field will be empty (in case of error)

    @NotEmpty
    private String organizationDomain;
}

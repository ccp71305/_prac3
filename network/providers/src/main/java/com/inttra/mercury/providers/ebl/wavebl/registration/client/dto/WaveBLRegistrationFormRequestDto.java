package com.inttra.mercury.providers.ebl.wavebl.registration.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WaveBLRegistrationFormRequestDto {
    private UserFormAdto user;
    private OrganizationFormAdto organization;
    private LegalEntityFormAdto legalEntity;
    private TrustedIssuerDto[] trustedIssuers;
    private String campaign;
    private String thirdParty = "INTTRA";
    private String thirdPartyId;
    private String thirdPartyUserId;
    private String requestToken;
}

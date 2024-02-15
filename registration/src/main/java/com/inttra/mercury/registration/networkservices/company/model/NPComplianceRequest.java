package com.inttra.mercury.registration.networkservices.company.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class NPComplianceRequest {

    @Valid
    @NotNull
    private String inttraCompanyId;

    @Valid
    @NotNull
    private String companyName;

    private Address address;

    private Contacts contacts;


}

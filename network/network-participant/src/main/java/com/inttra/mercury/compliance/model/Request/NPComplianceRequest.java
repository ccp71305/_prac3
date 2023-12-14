package com.inttra.mercury.compliance.model.Request;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class NPComplianceRequest {

    @Valid
    @NotEmpty
    private String inttraCompanyId;

    @Valid
    @NotEmpty
    private String companyName;

    private Address address;

    private Contacts contacts;


}

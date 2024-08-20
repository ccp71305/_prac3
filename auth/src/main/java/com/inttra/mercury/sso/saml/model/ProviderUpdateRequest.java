package com.inttra.mercury.sso.saml.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ProviderUpdateRequest {

    @NotBlank
    private String entityId;

    @NotBlank
    private String providerName;
}

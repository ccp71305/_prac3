package com.inttra.mercury.sso.oauth.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ProviderUpdateRequest {

    @NotBlank
    private String id;

    @NotNull
    private OAuthMetadataType metadataType;

    @NotBlank
    private String providerName;
}

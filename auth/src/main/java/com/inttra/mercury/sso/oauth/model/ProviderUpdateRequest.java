package com.inttra.mercury.sso.oauth.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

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

package com.inttra.mercury.sso.oauth.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ReferrerRequest {

    @NotEmpty
    private String id;

    @NotNull
    private OAuthMetadataType metadataType;

    @Size(min = 1)
    private List<String> referrerHostList;
}

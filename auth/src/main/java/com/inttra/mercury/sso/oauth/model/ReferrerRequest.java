package com.inttra.mercury.sso.oauth.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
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

package com.inttra.mercury.sso.saml.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class ReferrerRequest {

    @NotNull
    private String entityId;

    @Size(min = 1)
    private List<String> referrerHostList;
}

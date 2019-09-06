package com.inttra.mercury.auth.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.hibernate.validator.constraints.NotEmpty;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IdpConfig {

    @NonNull
    @NotEmpty
    private String entityId;

    @NonNull
    @NotEmpty
    private String privateKey;

    @NotEmpty
    @NonNull
    private String certificate;

    @NotEmpty
    @NonNull
    private String singleSignOnServiceUrlRedirect;

    @NotEmpty
    @NonNull
    private String singleSignOnServiceUrlPost;

    private Integer clockSkew = 60; // default value

    private Integer expiresAfter = 60; // default value

}

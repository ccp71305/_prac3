package com.inttra.mercury.auth.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.hibernate.validator.constraints.NotEmpty;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SamlComponentConfig {

    @NonNull
    @NotEmpty
    private String entityId;

    @NonNull
    @NotEmpty
    private String privateKey;

    @NotEmpty
    @NonNull
    private String certificate;

    private String privateKey2;

    private String certificate2;

    @NotEmpty
    @NonNull
    private String keyStorePassword;

    @NotEmpty
    @NonNull
    private String baseUrl;

    private Integer clockSkew = 60; // default value

    private Integer expiresAfter = 60; // default value
}

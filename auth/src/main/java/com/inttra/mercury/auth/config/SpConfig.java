package com.inttra.mercury.auth.config;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Data
@NoArgsConstructor
public class SpConfig extends SamlComponentConfig {

    @Builder
    public SpConfig(@NonNull String entityId, @NonNull String privateKey, @NonNull String certificate,
                    @NonNull String keyStorePassword, @NonNull String baseUrl, Integer clockSkew, Integer expiresAfter) {
        super(entityId, privateKey, certificate, keyStorePassword, baseUrl, clockSkew, expiresAfter);
    }

}

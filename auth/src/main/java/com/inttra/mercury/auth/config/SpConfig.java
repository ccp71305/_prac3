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
                    String privateKey2, String certificate2,
                    @NonNull String keyStorePassword, @NonNull String baseUrl, Integer clockSkew, Integer expiresAfter) {
        super(entityId, privateKey, certificate, privateKey2, certificate2, keyStorePassword, baseUrl, clockSkew, expiresAfter);
    }

}

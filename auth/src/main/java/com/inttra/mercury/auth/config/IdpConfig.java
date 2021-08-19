package com.inttra.mercury.auth.config;

import com.inttra.mercury.auth.config.assertion.AssertionCustomization;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.util.List;

@Data
@NoArgsConstructor
public class IdpConfig extends SamlComponentConfig {

    private List<AssertionCustomization> assertionCustomizations;

    @Builder
    public IdpConfig(@NonNull String entityId, @NonNull String privateKey, @NonNull String certificate,
                     String privateKey2, String certificate2,
                    @NonNull String keyStorePassword, @NonNull String baseUrl, Integer clockSkew, Integer expiresAfter,
                     List<AssertionCustomization> assertionCustomizations) {
        super(entityId, privateKey, certificate, privateKey2, certificate2, keyStorePassword, baseUrl, clockSkew, expiresAfter);

        this.assertionCustomizations = assertionCustomizations;

    }
}

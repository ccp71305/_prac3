package com.inttra.mercury.cam.core;

import com.google.inject.Provider;
import com.inttra.mercury.auth.model.InttraPrincipal;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@Slf4j
public class UserContext {

    private final Provider<InttraPrincipal> inttraPrincipal;

    public UserContext(Provider<InttraPrincipal> inttraPrincipal) {
        this.inttraPrincipal = inttraPrincipal;
    }

    public Optional<Integer> getCompanyId() {
        return getCurrentPrincipal().map(InttraPrincipal::getCompanyId);
    }

    public Optional<InttraPrincipal> getCurrentPrincipal() {
        try {
            return Optional.of(inttraPrincipal.get());
        } catch (RuntimeException e) {
            log.error("Unable to get current principal", e);
        }

        return Optional.empty();
    }
}

package com.inttra.mercury.cam.core;

import com.google.inject.Provider;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NoInttraPrincipalInContextException;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@Slf4j
public class InttraSecurityContext {

    private final Provider<InttraPrincipal> inttraPrincipal;

    public InttraSecurityContext(Provider<InttraPrincipal> inttraPrincipal) {
        this.inttraPrincipal = inttraPrincipal;
    }

    public Integer getCompanyId() {
        return tryGetCurrentPrincipal().map(InttraPrincipal::getCompanyId).orElseThrow(NoInttraPrincipalInContextException::new);
    }

    public Optional<Integer> tryGetCompanyId() {
        return tryGetCurrentPrincipal().map(InttraPrincipal::getCompanyId);
    }

    public InttraPrincipal getCurrentPrincipal() {
        return tryGetCurrentPrincipal().orElseThrow(NoInttraPrincipalInContextException::new);
    }

    public Optional<InttraPrincipal> tryGetCurrentPrincipal() {
        try {
            return Optional.of(inttraPrincipal.get());
        } catch (RuntimeException e) {
            log.error("Unable to get current principal", e);
        }

        return Optional.empty();
    }

    public Optional<User> tryGetCurrentUser() {
        Optional<InttraPrincipal> currentPrincipal = tryGetCurrentPrincipal();
        if (currentPrincipal.isPresent()) {
            InttraPrincipal inttraPrincipal = currentPrincipal.get();
            if (inttraPrincipal instanceof User) {
                return Optional.of((User) inttraPrincipal);
            }
        }

        return Optional.empty();
    }
}

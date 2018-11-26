package com.inttra.mercury.aw.uploads.infrastructure.authorization;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.infrastructure.aliasing.Alias;
import com.inttra.mercury.aw.uploads.infrastructure.aliasing.AliasConfiguration;

import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;

@Singleton
public class AuthorizationService {
    private final AliasConfiguration aliasConfiguration;

    @Inject
    public AuthorizationService(AliasConfiguration aliasConfiguration) {
        this.aliasConfiguration = aliasConfiguration;
    }

    public boolean isAuthorized(SecurityContext securityContext, String application, String type) {
        List<String> requiredRoles = requiredRoles(application, type);
        return requiredRoles.stream()
                .allMatch(securityContext::isUserInRole);
    }

    private List<String> requiredRoles(String application, String type) {
        Optional<Alias> aliasOrEmpty = aliasConfiguration.lookup(application, type);
        return aliasOrEmpty
                .map(Alias::getRequiredRoles)
                .orElseThrow(() -> new RuntimeException(
                        "Could not locate the required roles for " + application + "/" + type));
    }
}

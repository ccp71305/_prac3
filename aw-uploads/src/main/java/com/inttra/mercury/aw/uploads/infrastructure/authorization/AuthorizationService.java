package com.inttra.mercury.aw.uploads.infrastructure.authorization;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.infrastructure.uploadtype.UploadTypeConfig;
import com.inttra.mercury.aw.uploads.infrastructure.uploadtype.UploadTypeConfigs;

import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;

@Singleton
public class AuthorizationService {
    private final UploadTypeConfigs uploadTypeConfigs;

    @Inject
    public AuthorizationService(UploadTypeConfigs uploadTypeConfigs) {
        this.uploadTypeConfigs = uploadTypeConfigs;
    }

    public boolean isAuthorized(SecurityContext securityContext, String application, String type) {
        List<String> requiredRoles = requiredRoles(application, type);
        return requiredRoles.stream()
                .allMatch(securityContext::isUserInRole);
    }

    private List<String> requiredRoles(String application, String type) {
        Optional<UploadTypeConfig> uploadTypeConfigOrEmpty = uploadTypeConfigs.lookup(application, type);
        return uploadTypeConfigOrEmpty
                .map(UploadTypeConfig::getRequiredRoles)
                .orElseThrow(() -> new RuntimeException(
                        "Could not locate the required roles for " + application + "/" + type));
    }
}

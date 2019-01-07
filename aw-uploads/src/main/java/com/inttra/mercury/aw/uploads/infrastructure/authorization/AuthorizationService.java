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

    public boolean exists(String application, String type) {
        Optional<UploadTypeConfig> uploadTypeConfigOrEmpty = uploadTypeConfigs.lookup(application, type);
        return uploadTypeConfigOrEmpty.isPresent();
    }

    public boolean isAuthorized(SecurityContext securityContext, String application, String type) {
        List<String> allowedRoles = allowedRoles(application, type);
        return allowedRoles.stream()
                .anyMatch(securityContext::isUserInRole);
    }

    private List<String> allowedRoles(String application, String type) {
        Optional<UploadTypeConfig> uploadTypeConfigOrEmpty = uploadTypeConfigs.lookup(application, type);
        return uploadTypeConfigOrEmpty
                .map(UploadTypeConfig::getAllowedRoles)
                .orElseThrow(() -> new RuntimeException(
                        "Could not locate the required roles for " + application + "/" + type));
    }
}

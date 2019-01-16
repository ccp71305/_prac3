package com.inttra.mercury.cam.core.service.external;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;

@Slf4j
@Singleton
public class UploadClient {

    private static final String SERVICE_NAME = "upload";
    private static final String INIT_UPLOAD = "/uploads/status/{application}/{type}/init/{uploadTrackingId}";

    private final Client jerseyClient;
    private final String serviceUrl;
    private final AuthClient authClient;

    @Inject
    public UploadClient(final Client jerseyClient,
                        final ServiceLocator serviceLocator,
                        final AuthClient authClient) {
        this.jerseyClient = jerseyClient;
        final ServiceDefinition serviceDefinition = serviceLocator.findService(SERVICE_NAME)
                .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
        this.serviceUrl = serviceDefinition.getUri();
        this.authClient = authClient;
    }

    public void initUpload(String application, String type, String uploadTrackingId, InitUploadBody body) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(serviceUrl)
                .path(INIT_UPLOAD)
                .resolveTemplate("application", application)
                .resolveTemplate("type", type)
                .resolveTemplate("uploadTrackingId", uploadTrackingId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        try {
            request.put(Entity.entity(body, MediaType.APPLICATION_JSON_TYPE));
        } catch (Exception ex) {
            log.error("Cannot init upload.", ex);
            throw ex;
        }
    }

    @Data
    @Builder
    public static class InitUploadBody {
        private String fileName;
        private Integer inttraCompanyId;
        private String userLoginName;
        private String userName;
        private String userSurname;
    }

}

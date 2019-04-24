package com.inttra.mercury.cam.core.service.external;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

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
            Response response = request.put(Entity.entity(body, MediaType.APPLICATION_JSON_TYPE));
            if (response.getStatus() != HttpStatus.SC_OK) {
                throw new UnableToInitUploadTrackingException("Cannot init upload " + uploadTrackingId + ". Status: " + response.getStatus());
            }
            log.info("Successfully initialized upload item {}.", uploadTrackingId);
        } catch (Exception ex) {
            log.error("Exception on init upload " + uploadTrackingId + ".", ex);
            throw new UnableToInitUploadTrackingException(ex.getMessage());
        }
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class InitUploadBody {
        private String fileName;
        private Integer inttraCompanyId;
        private String userLoginName;
        private String userName;
        private String userSurname;
    }

    public static class UnableToInitUploadTrackingException extends RuntimeException {
        public UnableToInitUploadTrackingException(String message) {
            super(message);
        }
    }

}

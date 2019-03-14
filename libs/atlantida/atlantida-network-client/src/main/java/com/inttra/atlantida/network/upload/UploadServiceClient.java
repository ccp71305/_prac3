package com.inttra.atlantida.network.upload;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.auth.AccessToken;
import com.inttra.atlantida.network.auth.AuthClient;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Singleton
public class UploadServiceClient implements UploadClient {
    private static final String TRACK_UPLOAD = "/uploads/status/{application}/{type}/init/{uploadTrackingId}";

    private final Client jerseyClient;
    private final UploadServiceConfig uploadServiceConfig;
    private final AuthClient authClient;

    @Inject
    public UploadServiceClient(final Client jerseyClient,
                               final UploadServiceConfig uploadServiceConfig,
                               final AuthClient authClient) {
        this.jerseyClient = jerseyClient;
        this.uploadServiceConfig = uploadServiceConfig;
        this.authClient = authClient;
    }

    @Override
    public void trackUpload(String application, String type, String uploadTrackingId, UploadTrackingInfo uploadTrackingInfo) throws UnableToTrackUploadException {
        final AccessToken token = authClient.requestToken();
        final Invocation.Builder request = jerseyClient.target(uploadServiceConfig.getUri())
                .path(TRACK_UPLOAD)
                .resolveTemplate("application", application)
                .resolveTemplate("type", type)
                .resolveTemplate("uploadTrackingId", uploadTrackingId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        Response response = request.put(Entity.entity(uploadTrackingInfo, MediaType.APPLICATION_JSON_TYPE));
        if (response.getStatus() != Response.Status.OK.getStatusCode()) {
            throw new UnableToTrackUploadException("Cannot track upload " + uploadTrackingId + ". Status: " + response.getStatus());
        }
    }
}

package com.inttra.mercury.booking.networkservices.webhook;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.subscription.model.ActionParameter;
import com.inttra.mercury.subscription.model.Header;
import com.inttra.mercury.booking.util.Json;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.Response;
import javax.ws.rs.client.Client;

import java.util.List;

@Slf4j
@Singleton
public class WebHookService {

    private final Client client;

    @Inject
    public WebHookService(final Client client) {
        this.client = client;
    }

    @ExternalCall
    public Response postToWebHookUrl(ActionParameter actionParameter, Contract inputContract) {
        String url = actionParameter.getUrl();
        WebTarget webTarget = buildWebTarget(url);
        Invocation.Builder request = buildPostRequest(webTarget, actionParameter.getHeadersList());
        Response response = performPostRequest(request, inputContract);
        handleResponse(response, actionParameter);
        return response;
    }

    private WebTarget buildWebTarget(String url) {
        return client.target(url);
    }

    private Invocation.Builder buildPostRequest(WebTarget webTarget, List<Header> headers) {
        Invocation.Builder request = webTarget.request();
        if (headers != null) {
            for (Header header : headers) {
                request.header(header.getHeaderName(), header.getHeaderValue());
            }
        }
        return request;
    }

    private Response performPostRequest(Invocation.Builder request, Contract inputContract) {
        try {
            return request.post(Entity.json(Json.toJsonString(inputContract)), Response.class);
        } catch(Exception ex) {
            log.error("Webhook Failure due to ", ex.getMessage());
        }
        return null;
    }

    private void handleResponse(Response response, ActionParameter actionParameter) {
        if (response == null) {
            log.error("Post to Webhook failed for url: ", actionParameter.getUrl());
        } else if (response.getStatus() >= 400 && response.getStatus() <= 600) {
            log.error("Post to Webhook failed with status code: ", response.getStatus());
            response.close();
        } else {
            log.info("Successfully posted to Webhook url: ", actionParameter.getUrl());
        }
    }
}

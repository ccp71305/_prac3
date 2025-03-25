package com.inttra.mercury.booking.networkservices.webhook;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionParameter;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionParameterType;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.Response;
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
    public Response postToWebHookUrl(Action action, Contract inputContract, MetaData metaData) {
        String url = action.getRefId();
        WebTarget webTarget = buildWebTarget(url);
        Invocation.Builder request = buildPostRequest(webTarget, action.getActionParameters());
        Response response = performPostRequest(request, inputContract);
        handleResponse(response, url,metaData);
        return response;
    }

    private WebTarget buildWebTarget(String url) {
        return client.target(url);
    }

    private Invocation.Builder buildPostRequest(WebTarget webTarget, List<ActionParameter> actionParameters) {
        Invocation.Builder request = webTarget.request();
        if (actionParameters != null) {
            for (ActionParameter actionParameter : actionParameters) {
                if (ActionParameterType.HEADER.equals(actionParameter.getActionParameterType())) {
                    request.header(actionParameter.getName(), actionParameter.getValue());
                }
            }
        }
        return request;
    }

    private Response performPostRequest(Invocation.Builder request, Contract inputContract) {
        try {
            return request.post(Entity.json(Json.toJsonString(inputContract)), Response.class);
        } catch(Exception ex) {
            log.error("Webhook Failure due to {}", ex.getMessage());
        }
        return null;
    }

    private void handleResponse(Response response, String url,MetaData metaData) {
        if (response == null) {
            log.error("Post to Webhook failed for url: {} and workflowId {}", url, Booking.getWorkflowId(metaData));
        } else if (response.getStatus() >= 400 && response.getStatus() <= 600) {
            log.error("Post to Webhook failed with status code: {} for url: {} and workflowId{}", response.getStatus()
                    ,url,Booking.getWorkflowId(metaData));
            response.close();
        } else {
            log.info("Successfully posted to Webhook url: {} for workflowId {}", url,Booking.getWorkflowId(metaData));
            response.close();
        }
    }
}

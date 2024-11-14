package com.inttra.mercury.bookingoutbound.reprocess;

import com.amazonaws.services.lambda.runtime.LambdaLogger;

import com.inttra.mercury.partnerintegration.Authorizer;
import com.inttra.mercury.partnerintegration.Utils;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;

import static javax.ws.rs.core.MediaType.APPLICATION_JSON;

public class BookingOutboundService {

    private static final String REPROCESS_API_PATH = "/booking/outbound/";
    private static final String REPROCESS_API = "reprocess";
    private LambdaLogger logger;
    private Authorizer authorizer;
    private static final Client client = ClientBuilder.newBuilder().build();

    public BookingOutboundService(Authorizer authorizer, LambdaLogger logger) throws IOException {
        this.authorizer = authorizer;
        this.logger = logger;
    }

    public int postReprocessRequest(String inttraReferenceNumber, String sequenceNumber, String workflowId,
                                        String parentWorkflowId, String rootWorkflowId) throws IOException {
        try {
            String bookingServiceOutboundEndpoint = Utils.getBookingServiceUri() + REPROCESS_API_PATH + inttraReferenceNumber + "/" + REPROCESS_API;
            StringBuilder payload = new StringBuilder();
            payload.append("{\"sequenceNumber\":\"").append(sequenceNumber).
                    append("\", \"workflowId\":\"").append(workflowId).
                    append("\", \"parentWorkflowId\":\"").append(parentWorkflowId).
                    append("\", \"rootWorkflowId\":\"").append(rootWorkflowId).append("\"}");
            logger.log("Payload -> " + payload);
            Response response =  post(bookingServiceOutboundEndpoint, payload.toString(), authorizer.getToken().getAccessToken());
            return response.getStatus();
        } catch (Exception exception) {
            logger.log(exception.getMessage());
        }
        return Response.Status.SERVICE_UNAVAILABLE.getStatusCode();
    }

    public static Response post(String url, String payLoad, String token) {
        WebTarget target = client.target(url);
        Invocation.Builder builder = target.request().header("Authorization", "Bearer " + token) .accept(MediaType.APPLICATION_JSON);
        Response response = builder.post(Entity.entity(payLoad, APPLICATION_JSON));
        return response;
    }
}

package com.inttra.mercury.bookingoutbound.reprocess;

import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.inttra.mercury.authhelper.Authorizer;
import com.inttra.mercury.partnerintegration.Utils;

import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.io.IOException;

public class BookingOutboundService {

    private static final String REPROCESS_API_PATH = "/booking/outbound/";
    private static final String REPROCESS_API = "reprocess";
    private LambdaLogger logger;
    private Authorizer authorizer;

    public BookingOutboundService(Authorizer authorizer, LambdaLogger logger) throws IOException {
        this.authorizer = authorizer;
        this.logger = logger;
    }

    public boolean postReprocessRequest(String inttraReferenceNumber, String sequenceNumber, String workflowId,
                                        String parentWorkflowId, String rootWorkflowId) throws IOException {
        try {
            String bookingServiceOutboundEndpoint = Utils.getBookingServiceUri() + REPROCESS_API_PATH + inttraReferenceNumber + "/" + REPROCESS_API;
            Invocation.Builder request = ClientBuilder.newClient().target(bookingServiceOutboundEndpoint)
                    .queryParam("sequenceNumber", sequenceNumber)
                    .queryParam("workflowId", workflowId)
                    .queryParam("parentWorkflowId", parentWorkflowId)
                    .queryParam("rootWorkflowId", rootWorkflowId)
                    .request(MediaType.APPLICATION_JSON_TYPE)
                    .header(HttpHeaders.AUTHORIZATION, authorizer.getToken().getTokenType() + " " + authorizer.getToken().getAccessToken());
            String response = request.post(null, String.class);
            return Boolean.parseBoolean(response);
        } catch (Exception exception) {
            logger.log(exception.getMessage());
        }
        return false;
    }
}

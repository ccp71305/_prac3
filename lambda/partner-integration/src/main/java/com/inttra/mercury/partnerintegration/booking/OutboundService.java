package com.inttra.mercury.partnerintegration.booking;

import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.inttra.mercury.partnerintegration.Authorizer;
import com.inttra.mercury.partnerintegration.Utils;

import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Invocation;
import java.io.IOException;

public class OutboundService {

    private static final String PARTNER_INTEGRATION_API = "/booking/outbound/partnerintegration";
    private LambdaLogger logger;
    private Authorizer authorizer;

    public OutboundService(Authorizer authorizer, LambdaLogger logger) throws IOException {
        this.authorizer = authorizer;
        this.logger = logger;
    }

    public boolean postPartnerIntegrationSubscriptionRequest(String bookingId, String sequenceNumber, String partnerIntegrationCompanyId) throws IOException {
        String bookingServiceOutboundEndpoint = Utils.getBookingServiceUri() + PARTNER_INTEGRATION_API;
        Invocation.Builder request = ClientBuilder.newClient().target(bookingServiceOutboundEndpoint)
                .queryParam("bookingId", bookingId).queryParam("sequenceNumber", sequenceNumber)
                .queryParam("piInttraCompanyId", partnerIntegrationCompanyId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, authorizer.getToken().getTokenType() + " " + authorizer.getToken().getAccessToken());
        String response  = request.post(null, String.class);
        return Boolean.parseBoolean(response);
    }



}

package com.inttra.mercury.partnerintegration.booking;

import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.inttra.mercury.authhelper.Authorizer;
import com.inttra.mercury.partnerintegration.Utils;

import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.io.IOException;

public class OutboundService {

    private Authorizer authorizer;
    private static final String CLIENT_ID_STR = "clientId";
    private static final String CLIENT_SECRET_PATH_STR = "clientSecretPath";
    private static final String MERCURY_SERVICE_ENDPOINT = "mercuryServiceEndpoint";
    private LambdaLogger logger;

    private String clientId;
    private String clientSecret;
    private String mercuryServiceEndpoint;

    public OutboundService(LambdaLogger logger) throws IOException {
        clientId = Utils.genEnv(CLIENT_ID_STR);
        clientSecret = Utils.ssmParameterlookup(Utils.genEnv(CLIENT_SECRET_PATH_STR));
        mercuryServiceEndpoint = Utils.genEnv(MERCURY_SERVICE_ENDPOINT);
        authorizer = new Authorizer(mercuryServiceEndpoint + "/auth", clientId, clientSecret);
        this.logger = logger;
    }

    public boolean postPartnerIntegrationSubscriptionRequest(String bookingId, String sequenceNumber, String partnerIntegrationCompanyId) throws IOException {
        String bookingServiceOutboundEndpoint = mercuryServiceEndpoint + "/booking/outbound/partnerintegration";
        Invocation.Builder request = ClientBuilder.newClient().target(bookingServiceOutboundEndpoint)
                .queryParam("bookingId", bookingId).queryParam("sequenceNumber", sequenceNumber)
                .queryParam("piInttraCompanyId", partnerIntegrationCompanyId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, authorizer.getToken().getTokenType() + " " + authorizer.getToken().getAccessToken());
        boolean response  = request.post(null, boolean.class);
        return response;
    }



}

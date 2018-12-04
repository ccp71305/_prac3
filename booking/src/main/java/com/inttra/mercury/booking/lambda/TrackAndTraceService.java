package com.inttra.mercury.booking.lambda;

import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagement;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;

import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Invocation;

public class TrackAndTraceService {
    final static AWSSimpleSystemsManagement ssmClient = AWSSimpleSystemsManagementClientBuilder.defaultClient();

    private static final String TNT_SERVICE_ENDPOINT = "https://www.beta.inttra.com/portal/delphi/cloudbk/save";
    Object username = ssmClient.getParameters(null);
    Object password = ssmClient.getParameters(null);

    //private static final String AUTH_ENDPOINT = "auth";

    //private final String NETWORK_SERVICE_URI = System.getenv("NETWORK_SERVICE_URI");
    private final String CLIENT_ID = "tnt_client";
    //private final String CLIENT_SECRET_PATH  = System.getenv("CLIENT_SECRET_PATH");
    private String clientSecretValue;

    //private Token token;
    //private static final ObjectMapper om = new ObjectMapper();
    //private LambdaLogger logger;

    public TrackAndTraceService() throws Exception {

        clientSecretValue =  SSMParameterLookUp.getClientSecretFromSSM();

        if(StringUtils.isNullOrEmpty(clientSecretValue)) {
            throw  new Exception("client secret value cannot be empty.");
        }
    }

    public void sendToTNT(String bookingDetail) throws Exception {
       // final Token token = getToken();
        final Invocation.Builder request = ClientBuilder.newClient().target(NETWORK_SERVICE_URI + "/" + BLACKLIST_SERVICE_ENDPOINT)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());
        String requestMessage =  "";
        try {
            requestMessage = om.writeValueAsString(blacklistEmail);
            logger.log("Request message : " +  requestMessage);
            String responseMessage = request.post(Entity.entity(requestMessage,MediaType.APPLICATION_JSON), String.class);
            logger.log("Response Message : " + responseMessage);
            return om.readValue(responseMessage, BlacklistEmail.class);
        }
        catch (JsonProcessingException e) {
            throw e;
        } catch (IOException e) {
            throw e;
        }

    }
}

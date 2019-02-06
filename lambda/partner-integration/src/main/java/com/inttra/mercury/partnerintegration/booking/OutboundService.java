package com.inttra.mercury.partnerintegration.booking;

import com.inttra.mercury.authhelper.Authorizer;
import com.inttra.mercury.partnerintegration.Utils;

public class OutboundService {

    private Authorizer authorizer;
    private static final String CLIENT_ID_STR = "ClientID";
    private static final String CLIENT_SECRET_PATH_STR = "ClientSecretPath";
    private static final String MERCURY_ENDPOINT = "MercuryEndpoint";

    private String clientId;
    private String clientSecret;
    private String authServiceEndpoint;


    public OutboundService() {
        clientId = Utils.genEnv(CLIENT_ID_STR);
        clientSecret = Utils.ssmParameterlookup(Utils.genEnv(CLIENT_SECRET_PATH_STR));
        authServiceEndpoint = Utils.genEnv(MERCURY_ENDPOINT) + "/auth";
        authorizer = new Authorizer(authServiceEndpoint, clientId, clientSecret);
    }



}

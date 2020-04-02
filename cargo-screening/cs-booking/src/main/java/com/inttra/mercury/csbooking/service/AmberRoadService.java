package com.inttra.mercury.csbooking.service;

import com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1;
import com.inttra.mercury.csbooking.elasticsearch.Indexer;
import com.inttra.mercury.csbooking.lambda.HandlerSupport;
import com.inttra.mercury.module.JestModule;
import io.searchbox.client.JestClient;
import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import static com.inttra.mercury.csbooking.lambda.IndexerHandler.*;
import static com.inttra.mercury.csbooking.lambda.IndexerHandler.READ_TIMEOUT_MILLIS_PROPERTY;

public class AmberRoadService {

    private String endpointUrl;
    private String userId;
    private String password;
    private int connTimeoutMillis;
    private int readTimeoutMillis;


    public AmberRoadService() {
        this(HandlerSupport.getenv("AMBER_ROAD_ENDPOINT_URL_PROPERTY", x -> x),
                HandlerSupport.getenv("AMBER_ROAD_USER_ID_PROPERTY", x -> x),
                HandlerSupport.getenv("AMBER_ROAD_PASSWORD_PROPERTY", x -> x),
                HandlerSupport.getenv(CONN_TIMEOUT_MILLIS_PROPERTY, Integer::parseInt, 5000),
                HandlerSupport.getenv(READ_TIMEOUT_MILLIS_PROPERTY, Integer::parseInt, 10000)
                );
    }

    public AmberRoadService(String endpointUrl, String userId, String password, int connTimeoutMillis, int readTimeoutMillis) {
        this.endpointUrl = endpointUrl;
        this.userId = userId;
        this.password = password;
        this.connTimeoutMillis = connTimeoutMillis;
        this.readTimeoutMillis = readTimeoutMillis;
    }

    public String callService(CARGOSCREENINGINBOUNDV1 cargoScreeningInbound) {
        HttpAuthenticationFeature feature = HttpAuthenticationFeature.basic(userId, password);
        Client client = ClientBuilder.newClient();
        client.register(feature);
        WebTarget webTarget
                = client.target(endpointUrl);
        Invocation.Builder invocationBuilder
                = webTarget.request(MediaType.APPLICATION_XML);
        Response response
                = invocationBuilder
                .post(Entity.entity(cargoScreeningInbound, MediaType.APPLICATION_XML));

        if (response.getStatus() == 200) {
            return response.readEntity(String.class);
        } else {
            System.out.println(response);
        }
        return null;
    }

}

package com.inttra.mercury.csbooking.service;

import com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1;
import com.inttra.mercury.csbooking.lambda.HandlerSupport;
import com.inttra.mercury.csbooking.lambda.SSMParameterLookUp;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.client.ClientProperties;
import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import static com.inttra.mercury.csbooking.lambda.CargoScreenHandler.*;

@Slf4j
public class AmberRoadService {
    private final String endpointUrl;
    private final String userId;
    private final String password;
    private final int connectionTimeoutInMillis;
    private final int readTimeoutInMillis;

    private static final Integer MAX_RETRIES = 2;

    public AmberRoadService() {
        this(HandlerSupport.getenv(AMBER_ROAD_ENDPOINT_URL_PROPERTY, x -> x),
                HandlerSupport.getenv(AMBER_ROAD_USERID_PROPERTY, x -> x),
                HandlerSupport.getenv(AMBER_ROAD_PASSWORD_PROPERTY, x -> x),
                HandlerSupport.getenv(AMBER_ROAD_CONN_TIMEOUT_MILLIS, x -> x),
                HandlerSupport.getenv(AMBER_ROAD_READ_TIMEOUT_MILLIS, x -> x)
        );
    }

    public AmberRoadService(String endpointUrl, String userIdParameter, String passwordParameter,
                            String connectionTimeoutInMillis, String readTimeoutInMillis) {
        this.endpointUrl = endpointUrl;
        this.userId = SSMParameterLookUp.lookup(userIdParameter);
        this.password = SSMParameterLookUp.lookup(passwordParameter);
        this.connectionTimeoutInMillis = Integer.parseInt(connectionTimeoutInMillis);
        this.readTimeoutInMillis = Integer.parseInt(readTimeoutInMillis);
    }

    public String callService(CARGOSCREENINGINBOUNDV1 cargoScreeningInbound) {
        cargoScreeningInbound.getINTEGRATIONMESSAGECONTROL().setUSERID(userId);
        HttpAuthenticationFeature feature = HttpAuthenticationFeature.basic(userId, password);
        Client client = ClientBuilder.newClient();
        client.property(ClientProperties.CONNECT_TIMEOUT, connectionTimeoutInMillis);
        client.property(ClientProperties.READ_TIMEOUT, readTimeoutInMillis);
        client.register(feature);
        WebTarget webTarget
                = client.target(endpointUrl);
        Invocation.Builder invocationBuilder
                = webTarget.request(MediaType.APPLICATION_XML);

        for (int retryIndex = 0; retryIndex < MAX_RETRIES; retryIndex++) {
            try {
                Response response
                        = invocationBuilder
                        .post(Entity.xml(JAXBUtil.getString(cargoScreeningInbound)));
                if (response.getStatus() == 200)
                    return response.readEntity(String.class);
                else
                    log.error(response.readEntity(String.class));
            } catch (Exception ex) {
                log.error("Error in AmberRoad Call", ex);
            }
        }
        throw new RecoverableException("Call to AmberRoad failed");
    }
}
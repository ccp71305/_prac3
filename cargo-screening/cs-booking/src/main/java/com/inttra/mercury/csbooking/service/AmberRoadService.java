package com.inttra.mercury.csbooking.service;

import com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1;
import com.inttra.mercury.csbooking.lambda.HandlerSupport;
import com.inttra.mercury.csbooking.lambda.SSMParameterLookUp;
import lombok.extern.slf4j.Slf4j;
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
    private String endpointUrl;
    private String userId;
    private String password;

    public AmberRoadService() {
        this(HandlerSupport.getenv(AMBER_ROAD_ENDPOINT_URL_PROPERTY, x -> x),
                HandlerSupport.getenv(AMBER_ROAD_USERID_PROPERTY, x -> x),
                HandlerSupport.getenv(AMBER_ROAD_PASSWORD_PROPERTY, x -> x)
        );
    }

    public AmberRoadService(String endpointUrl, String userIdParameter, String passwordParameter) {
        this.endpointUrl = endpointUrl;
        this.userId = SSMParameterLookUp.lookup(userIdParameter);
        this.password = SSMParameterLookUp.lookup(passwordParameter);
    }

    public String callService(CARGOSCREENINGINBOUNDV1 cargoScreeningInbound) {
        cargoScreeningInbound.getINTEGRATIONMESSAGECONTROL().setUSERID(userId);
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
            log.error(response.toString());
            //TODO : Retry
        }
        return null;
    }

}

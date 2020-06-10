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
        WebTarget webTarget = client.target(endpointUrl);
        Invocation.Builder invocationBuilder = webTarget.request(MediaType.APPLICATION_XML);
        String request = JAXBUtil.getString(cargoScreeningInbound, true);
        log.info("Cargo Screen Request - " + request);
        long start = System.currentTimeMillis();

        Response response;
        try {
            response = invocationBuilder.post(Entity.xml(request));
            log.info(String.format("Time Taken for the Cargo Screen call with inttraRef %s in ms: %s",
                    cargoScreeningInbound.getINTEGRATIONMESSAGECONTROL().getBUSKEY().getTXID(),
                    (System.currentTimeMillis() - start)));
        } catch (Exception  ex){
            log.error(String.format("Time Taken for the Cargo Screen call with inttraRef %s in ms: %s Exception-%s",
                    cargoScreeningInbound.getINTEGRATIONMESSAGECONTROL().getBUSKEY().getTXID(),
                    (System.currentTimeMillis() - start), ex.getCause()));
            throw ex;
        }

        if (response.getStatus() == Response.Status.OK.getStatusCode()
                || response.getStatus() == Response.Status.CREATED.getStatusCode()) {
            return response.readEntity(String.class);
        }

        log.error(String.format("Cargo Screen Response - StatusCode:%s - Message:%s", response.getStatus(),
                response.readEntity(String.class)));
        throw new RecoverableException("Call to AmberRoad failed for InttraRef" +
                cargoScreeningInbound.getINTEGRATIONMESSAGECONTROL().getBUSKEY().getTXID());
    }
}
package com.inttra.mercury.cam.core.service.external;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.CountryToContinent;
import com.inttra.mercury.cam.core.model.TradeLane;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Singleton
public class CarrierServiceServiceClient {
    private static final String SERVICE_NAME = "carrier-service";
    private static final String GET_SERVICE_BY_ID = "/network/carrier/service/{serviceId}";
    private static final String GET_PORTS_BY_SERVICE_ID = "/network/carrier/service/{serviceId}/ports";
    private static final String GET_SERVICES_BY_PATH = "/network/carrier/service/";
    private static final String GET_COUNTRY_TO_CONTINENT = "/network/continents/countries";
    private static final String GET_TRADE_LANE = "/network/tradelanes/matching/{serviceId}";
    private final Client jerseyClient;
    private final String serviceUrl;
    private final AuthClient authClient;

    @Inject
    public CarrierServiceServiceClient(final Client jerseyClient,
                                       final ServiceLocator serviceLocator,
                                       final AuthClient authClient) {
        this.jerseyClient = jerseyClient;
        final ServiceDefinition serviceDefinition = serviceLocator.findService(SERVICE_NAME)
                .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
        this.serviceUrl = serviceDefinition.getUri();
        this.authClient = authClient;
    }

    public Optional<CarrierService> getServiceById(final Integer serviceId) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(serviceUrl + GET_SERVICE_BY_ID)
                .resolveTemplate("serviceId", serviceId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        try {
            final CarrierService carrierService = request.get(CarrierService.class);
            return Optional.of(carrierService);
        } catch (Exception ex) {
            log.error("Cannot get carrier service with id: " + serviceId, ex);
            return Optional.empty();
        }
    }

    public List<CarrierService> findServicesBy(Integer carrierParticipantId, Integer loadLocationId, Integer dischargeLocationId) {
        return findServicesBy(carrierParticipantId, loadLocationId, dischargeLocationId, null, null);
    }

    public List<CarrierService> findServicesBy(Integer carrierParticipantId, Integer loadLocationId, Integer dischargeLocationId,
                                               String tradeLane, String serviceName) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(serviceUrl + GET_SERVICES_BY_PATH)
                .queryParam("participantid", carrierParticipantId)
                .queryParam("load", loadLocationId)
                .queryParam("discharge", dischargeLocationId)
                .queryParam("tradelane", tradeLane)
                .queryParam("name", serviceName)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        return request.get(new GenericType<List<CarrierService>>() {
        });
    }

    public List<CarrierServicePort> getPorts(final Integer serviceId, String tradeLane) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(serviceUrl + GET_PORTS_BY_SERVICE_ID)
                .resolveTemplate("serviceId", serviceId)
                .queryParam("polByTradeLane", tradeLane)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        return request.get(new GenericType<List<CarrierServicePort>>() {
        });
    }

    public List<CountryToContinent> getCountryToContinentMapping() {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(serviceUrl + GET_COUNTRY_TO_CONTINENT)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        return request.get(new GenericType<List<CountryToContinent>>() {
        });
    }

    /**
     * Does not work properly according to the business needs
     */
    @Deprecated
    public Optional<TradeLane> getTradeLane(final Integer serviceId, Integer portLocationId) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(serviceUrl + GET_TRADE_LANE)
                .resolveTemplate("serviceId", serviceId)
                .queryParam("pol", portLocationId)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());
        try {
            return Optional.of(request.get(TradeLane.class));
        } catch (Exception e) {
            log.error(String.format("Cannot get tradelane by service=%s with port=%s", serviceId, portLocationId), e);
            return Optional.empty();
        }
    }
}

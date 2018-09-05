package com.inttra.mercury.shipment.client;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rest.ServiceLocator;
import com.inttra.mercury.shipment.client.rto.CarrierData;
import com.inttra.mercury.shipment.client.rto.NetworkParticipant;
import com.inttra.mercury.shipment.exception.ShipmentRequestException;
import com.inttra.mercury.shipment.exception.ShipmentRequestException.SHIPMENT_REQ_EX;
import java.util.List;
import java.util.Optional;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class NetworkParticipantServiceClient {

    private static final String SERVICE_NAME = "network-participant";
    private static final String GET_NP_BY_PATH = "/network/reference/participants";

    private final Client jerseyClient;
    private final String npServiceUrl;
    private final AuthClient authClient;

    @Inject
    public NetworkParticipantServiceClient(final Client jerseyClient,
            final ServiceLocator serviceLocator,
            final AuthClient authClient) {
        this.jerseyClient = jerseyClient;
        final ServiceDefinition npService = serviceLocator.findService(SERVICE_NAME)
                .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
        this.npServiceUrl = npService.getUri();
        this.authClient = authClient;
    }

    public CarrierData getCarrierDataByScac(String scac) {
        Optional<NetworkParticipant> networkParticipantOptional = findNetworkParticipantByScac(scac);
        if (networkParticipantOptional.isPresent()) {
            NetworkParticipant networkParticipant = networkParticipantOptional.get();
            return mapToCarrierData(networkParticipant);
        } else {
            throw new ShipmentRequestException(SHIPMENT_REQ_EX.NO_CARRIER_FOUND_WITH_SCAC);
        }
    }

    public Optional<NetworkParticipant> findNetworkParticipantByScac(String scac) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(npServiceUrl + GET_NP_BY_PATH)
                .queryParam("scacCode", scac)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        try {
            final List<NetworkParticipant> networkParticipants = request.get(new GenericType<List<NetworkParticipant>>() {
            });

            if (networkParticipants != null && !networkParticipants.isEmpty()) {
                return Optional.of(networkParticipants.get(0));
            } else {
                return Optional.empty();
            }
        } catch (NotFoundException ex) {
            log.error("Cannot get networkParticipant with scacCode: " + scac, ex);
            return Optional.empty();
        }
    }

    private CarrierData mapToCarrierData(NetworkParticipant networkParticipant) {
        CarrierData carrierData = new CarrierData();
        carrierData.setInttraCompanyId(networkParticipant.getInttraCompanyId().toString());
        carrierData.setCarrierName(networkParticipant.getName());
        carrierData.setScac(networkParticipant.getScacCode());
        return carrierData;
    }
}

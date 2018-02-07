package com.inttra.mercury.booking.client;

import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.inject.Singleton;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;

import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.booking.model.Common.Artifacts.Alias;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rest.ServiceLocator;

@Singleton
public class NetworkParticipantServiceClient {

  private static final Logger logger =
      LoggerFactory.getLogger(NetworkParticipantServiceClient.class);

  private static final String SERVICE_NAME = "network-participant";

  private final Client jerseyClient;

  private final String npServiceUrl;

  private final AuthClient authClient;

  private final NetworkParticipantServiceImpl networkParticipantService;

  @Inject
  public NetworkParticipantServiceClient(
      final Client jerseyClient, final ServiceLocator serviceLocator, final AuthClient authClient,
      final NetworkParticipantServiceImpl networkParticipantService) {
    this.networkParticipantService = networkParticipantService;
    this.jerseyClient = jerseyClient;
    final ServiceDefinition npService =
        serviceLocator
            .findService(SERVICE_NAME)
            .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
    this.npServiceUrl = npService.getUri();
    this.authClient = authClient;
    logger.info(String.format("NetworkParticipantServiceClient service URL is %s", npServiceUrl));
  }

  public NetworkParticipant getNetworkParticipantByInttraCompanyId(String inttraCompanyId) {
    return networkParticipantService.getByInttraCompanyIdFromCache(inttraCompanyId).orElse(null);
  }

  public NetworkParticipant getNetworkParticipantByScac(String scac) {
    return getNetworkParticipantById("scacCode", scac);
  }

  public NetworkParticipant getNetworkParticipant(Integer networkParticipantId) {
    Token token = authClient.getToken();
    Invocation.Builder request =
        jerseyClient
            .target(
                String.format(
                    "%s/network/reference/participants/{networkParticipantId}", npServiceUrl))
            .resolveTemplate("networkParticipantId", networkParticipantId)
            .request(MediaType.APPLICATION_JSON_TYPE)
            .header(
                HttpHeaders.AUTHORIZATION,
                String.format("%s %s", token.getTokenType(), token.getAccessToken()));
    try {
      return request.get(NetworkParticipant.class);
    } catch (NotFoundException e) {
      return null;
    }
    
  }

  public NetworkParticipant getNetworkParticipantById(String idType, String id) {
    Token token = authClient.getToken();
    Invocation.Builder request =
        jerseyClient
            .target(String.format("%s/network/reference/participants", npServiceUrl))
            .queryParam(idType, id)
            .request(MediaType.APPLICATION_JSON_TYPE)
            .header(
                HttpHeaders.AUTHORIZATION,
                String.format("%s %s", token.getTokenType(), token.getAccessToken()));
    List<NetworkParticipant> networkParticipants =
        request.get(new GenericType<List<NetworkParticipant>>() {});
    if (networkParticipants != null) {
      if (networkParticipants.size() == 1) {
        return networkParticipants.get(0);
      } else if (networkParticipants.size() == 0) {
        return null;
      } else {
        throw new IllegalStateException(
            String.format(
                "Found multiple NetworkParticipant objects with id type %s and id %s", idType, id));
      }
    } else {
      return null;
    }
  }
  
  public List<NetworkParticipant> getNetworkParticipantsByParentId(Integer networkParticipantId) {
      Token token = authClient.getToken();
      Invocation.Builder request = jerseyClient.target(String.format("%s/network/reference/participants", npServiceUrl))
      		.queryParam("globalParentId", networkParticipantId)
              .request(MediaType.APPLICATION_JSON_TYPE)
              .header(HttpHeaders.AUTHORIZATION, String.format("%s %s", token.getTokenType(), token.getAccessToken()));
      return request.get(new GenericType<List<NetworkParticipant>>() {});
  }

  public Alias getAlias(String aliasOwner, String alias) {
    final Token token = authClient.getToken();
    final Invocation.Builder request =
        jerseyClient
            .target(npServiceUrl)
            .path("/network/participants/aliases/{alias}")
            .resolveTemplate("alias", alias)
            .queryParam("participantId", aliasOwner)
            .request(MediaType.APPLICATION_JSON_TYPE)
            .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());
    try {
      return request.get(Alias.class);
    } catch (NotFoundException e) {
      return null;
    }
  }
    
  public Map<Integer, Boolean> verifyConnection(Integer globalParticipantId, Set<Integer> targetNetworkParticipantIds) {
        Token token = authClient.getToken();
        WebTarget target = jerseyClient.target(String.format("%s/network/connections/verify", npServiceUrl))
    			.queryParam("globalParticipantId", globalParticipantId)
    			.queryParam("type", "carrier")
    			.queryParam("module", "booking");
        for (Integer targetId : targetNetworkParticipantIds) {
        	target = target.queryParam("targetId", targetId);
        }
        Invocation.Builder request = target.request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, String.format("%s %s", token.getTokenType(), token.getAccessToken()));
        return request.get(new GenericType<Map<Integer, Boolean>>() {});
    }

}

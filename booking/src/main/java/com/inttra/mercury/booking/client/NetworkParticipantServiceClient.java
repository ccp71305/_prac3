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

import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasServiceImpl;
import com.inttra.mercury.booking.networkservices.connections.ConnectionsService;
import com.inttra.mercury.booking.networkservices.connections.model.ConnectionType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantQuery;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.participant.model.ModuleType;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.booking.model.Common.Artifacts.Alias;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rest.ServiceLocator;

@Slf4j
@Singleton
public class NetworkParticipantServiceClient {

  private final NetworkParticipantService networkParticipantService;

  private final ParticipantsAliasService participantsAliasService;

  private final ConnectionsService connectionsService;

  @Inject
  public NetworkParticipantServiceClient(
      final NetworkParticipantServiceImpl networkParticipantService,
      final ParticipantsAliasServiceImpl participantsAliasService,
      final ConnectionsService connectionsService) {
    this.networkParticipantService = networkParticipantService;
    this.participantsAliasService = participantsAliasService;
    this.connectionsService = connectionsService;
  }

  public NetworkParticipant getNetworkParticipantByInttraCompanyId(String inttraCompanyId) {
    return networkParticipantService.getByInttraCompanyId(inttraCompanyId).orElse(null);
  }

  public NetworkParticipant getNetworkParticipantByScac(String scacCode) {
    return this.networkParticipantService.getByScacCode(scacCode).orElse(null);
  }

  public NetworkParticipant getNetworkParticipant(Integer networkParticipantId) {
    return this.networkParticipantService.getByNetworkParticipantId(networkParticipantId).orElse(null);
  }
  
  public List<NetworkParticipant> getNetworkParticipantsByParentId(Integer networkParticipantId) {
      NetworkParticipantQuery query = NetworkParticipantQuery.builder()
              .globalParentId(String.valueOf(networkParticipantId))
              .build();
      return networkParticipantService.getNetworkParticipants(query);
  }

  public Alias getAlias(String alias, int participantId) {
    return this.participantsAliasService.getByParticipantId(alias, participantId).orElse(null);
  }
    
  public Map<Integer, Boolean> verifyConnection(Integer globalParticipantId, Set<Integer> targetNetworkParticipantIds) {
      return connectionsService.verify(globalParticipantId, ConnectionType.CARRIER, ModuleType.Booking, targetNetworkParticipantIds);
  }

}

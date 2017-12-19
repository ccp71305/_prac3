package com.inttra.mercury.booking.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.inject.Inject;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.client.NetworkParticipantServiceClient;
import com.inttra.mercury.booking.model.Common.Artifacts.Alias;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;

/** Interfaces to Mercury services. */
public class PlatformService {

  private NetworkParticipantServiceClient networkParticipantServiceClient;

  @Inject
  public PlatformService(NetworkParticipantServiceClient networkParticipantServiceClient) {
    this.networkParticipantServiceClient = networkParticipantServiceClient;
  }

  /** Given a Principal, return the INTTRA ID of their organization. */
  public String getOrganization(Principal actor) {
    return null;
  }

  /** Given an alias, resolve it to an INTTRA ID. */
  public String resolvePartyAlias(String aliasOwnerInttraId, String alias) {
    NetworkParticipant aliasOwner =
        networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(aliasOwnerInttraId);
    if (aliasOwner != null) {
      Alias a = networkParticipantServiceClient.getAlias(String.valueOf(aliasOwner.getId()), alias);
      if (a != null) {
        NetworkParticipant referencedNetworkParticipant =
            networkParticipantServiceClient.getNetworkParticipant(String.valueOf(a.getRefId()));
        if (referencedNetworkParticipant != null) {
          return referencedNetworkParticipant.getInttraCompanyId();
        } else {
          throw new IllegalStateException();
        }
      } else {
        return null;
      }
    } else {
      return null;
    }
  }

  /** Given a SCAC, resolve it to an INTTRA ID. */
  public String resolveScac(String scac) {
    NetworkParticipant networkParticipant =
        networkParticipantServiceClient.getNetworkParticipantByScac(scac);
    if (networkParticipant != null) {
      return networkParticipant.getInttraCompanyId();
    } else {
      return null;
    }
  }

  /** Indicate whether the supplied string is a valid INTTRA ID. */
  public boolean isValidInttraId(String inttraId) {
    NetworkParticipant networkParticipant =
        networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(inttraId);
    return networkParticipant != null;
  }

  /** Indicate whether a shipper or forwarder can book with the indicated carrier. */
  boolean bookingRelationshipExists(String carrierId, String carrierCounterPartyId) {
    return false;
  }
}

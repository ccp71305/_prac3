package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.util.MessageSupport;

import javax.inject.Inject;

/** Logic for deriving carrier identity from booking inputs. */
public class PartyLocator {

  private static final MessageSupport messages = new MessageSupport("PartyValidations");
  private PlatformService platformService;

  @Inject
  public PartyLocator(PlatformService platformService) {
    this.platformService = platformService;
  }

  public Party resolveParty(Party party, String ownerId) {
    if (party == null) {
      return null;
    }

    // if party id is not null, validate if the ID is valid inttra company id or not
    if (!isNullOrEmpty(party.getPartyId())) {
      NetworkParticipant partyNetworkNetworkParticpantFromId =
          platformService.resolveInttraId(party.getPartyId());
      if (partyNetworkNetworkParticpantFromId != null) {
        return new SimpleParty(
            party.getPartyRole(),
            partyNetworkNetworkParticpantFromId.getInttraCompanyId(),
            partyNetworkNetworkParticpantFromId.getName());
      } else {
        throw new IllegalArgumentException(
            messages.resolveMessage(
                "PV-14",
                MessageSupport.newELContext(
                    "partyRole", party.getPartyRole(), "partyId", party.getPartyId())));
      }
    } else if (!isNullOrEmpty(party.getPartyAlias())) {
      // if party alias is not null, validate if the alias is owned by
      // Owner or not
      if (party.getPartyRole() == PartyRole.Carrier) {
        // if party is carrier check for valid scac first
        NetworkParticipant carrierNetworkParticipantFromScac =
            platformService.resolveScac(party.getPartyAlias());
        if (carrierNetworkParticipantFromScac != null) {
          return new SimpleParty(
              PartyRole.Carrier,
              carrierNetworkParticipantFromScac.getInttraCompanyId(),
              carrierNetworkParticipantFromScac.getName());
        } else {
          if (ownerId == null) {
            throw new IllegalArgumentException(
                messages.resolveMessage(
                    "PV-22", MessageSupport.newELContext("SCAC", party.getPartyId())));
          }
        }
      }

      // if party alias is not null, validate if the alias is owned by
      // Owner or not
      NetworkParticipant partyNetworkParticipantFromAlias =
          platformService.resolvePartyAlias(ownerId, party.getPartyAlias());
      if (partyNetworkParticipantFromAlias != null) {
        return new SimpleParty(
            party.getPartyRole(),
            partyNetworkParticipantFromAlias.getInttraCompanyId(),
            partyNetworkParticipantFromAlias.getName());
      } else {
        throw new IllegalArgumentException(
            messages.resolveMessage(
                "PV-13",
                MessageSupport.newELContext(
                    "partyRole", party.getPartyRole(), "partyId", party.getPartyId())));
      }
    }
    return null;
  }

  private Boolean isNullOrEmpty(String value) {
    if (value == null || value.isEmpty()) {
      return true;
    } else {
      return false;
    }
  }
}

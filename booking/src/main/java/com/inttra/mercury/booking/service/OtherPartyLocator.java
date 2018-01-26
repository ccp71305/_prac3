package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.util.MessageSupport;

import javax.inject.Inject;

/** Logic for deriving carrier identity from booking inputs. */
public class OtherPartyLocator implements PartyLocator {

  private static final MessageSupport messages = new MessageSupport("PartyValidations");
  private PlatformService platformService;

  @Inject
  public OtherPartyLocator(PlatformService platformService) {
    this.platformService = platformService;
  }

  @Override
  public Party getParty(Contract input) {
    BookerLocator bookerLocator = new BookerLocator(this.platformService);
    Party booker = bookerLocator.getParty(input);
    return getParty(input.getCarrier(), booker);
  }

  public Party getParty(Party party, Party booker) {
    if (party == null) {
      return null;
    }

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
      if (party.getPartyRole() == PartyRole.Carrier) {
        NetworkParticipant carrierNetworkParticipantFromScac =
            platformService.resolveScac(party.getPartyAlias());
        if (carrierNetworkParticipantFromScac != null) {
          return new SimpleParty(
              PartyRole.Carrier,
              carrierNetworkParticipantFromScac.getInttraCompanyId(),
              carrierNetworkParticipantFromScac.getName());
        } else {
          if (booker == null) {
            throw new IllegalArgumentException(
                messages.resolveMessage(
                    "PV-22", MessageSupport.newELContext("SCAC", party.getPartyId())));
          }
        }

        NetworkParticipant partyNetworkParticipantFromAlias =
            platformService.resolvePartyAlias(booker.getPartyId(), party.getPartyAlias());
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

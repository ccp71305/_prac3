package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import javax.inject.Inject;

/** Logic for deriving submitter identity from booking inputs. */
public class BookerLocator implements PartyLocator {

  public static final String INTTRA_ALIAS_OWNER = "1000";

  private PlatformService platformService;

  @Inject
  public BookerLocator(PlatformService platformService) {
    this.platformService = platformService;
  }

  @Override
  public Party getParty(Contract contract) {
    Party booker = contract.getBooker();
    if (booker == null) {
      return null;
    }

    if (!isNullOrEmpty(booker.getPartyId())) {
      NetworkParticipant bookerNetworkNetworkParticpantFromId =
          platformService.resolveInttraId(booker.getPartyId());
      if (bookerNetworkNetworkParticpantFromId != null) {
        return new SimpleParty(
            PartyRole.Booker,
            bookerNetworkNetworkParticpantFromId.getInttraCompanyId(),
            bookerNetworkNetworkParticpantFromId.getName());
      } else {
        throw new IllegalArgumentException(
            String.format(
                "Booker party ID '%s' is invalid. It must be either a valid INTTRA Company ID or a valid Partner Alias configured in INTTRA.",
                booker.getPartyId()));
      }
    } else if (!isNullOrEmpty(booker.getPartyAlias())) {
      NetworkParticipant bookerNetworkNetworkParticpantFromAlias =
          platformService.resolvePartyAlias(INTTRA_ALIAS_OWNER, booker.getPartyAlias());
      if (bookerNetworkNetworkParticpantFromAlias != null) {
        return new SimpleParty(
            PartyRole.Booker,
            bookerNetworkNetworkParticpantFromAlias.getInttraCompanyId(),
            bookerNetworkNetworkParticpantFromAlias.getName());
      } else {
        throw new IllegalArgumentException(
            String.format(
                "Booker party ID '%s' is invalid. It must be either a valid INTTRA Company ID or a valid Partner Alias configured in INTTRA.",
                booker.getPartyAlias()));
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

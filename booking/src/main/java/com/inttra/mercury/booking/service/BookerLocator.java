package com.inttra.mercury.booking.service;

import javax.inject.Inject;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;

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
    if (booker == null) return null;

    if (!isNullOrEmpty(booker.getPartyId())) {
      if (platformService.isValidInttraId(booker.getPartyId())) {
        return new SimpleParty(PartyRole.Booker, booker.getPartyId());
      } else {
        throw new IllegalArgumentException(
            String.format("Invalid bookerId provided : %s", booker.getPartyId()));
      }
    } else if (!isNullOrEmpty(booker.getPartyAlias())) {
      String bookerIdFromAlias =
          platformService.resolvePartyAlias(INTTRA_ALIAS_OWNER, booker.getPartyAlias());
      if (!isNullOrEmpty(bookerIdFromAlias)) {
        return new SimpleParty(PartyRole.Booker, bookerIdFromAlias);
      } else {
        throw new IllegalArgumentException(
            String.format("Can't resolve booker from partyAlias %s", booker.getPartyAlias()));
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

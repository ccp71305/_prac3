package com.inttra.mercury.booking.service;

import javax.inject.Inject;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import sun.java2d.pipe.SpanShapeRenderer;

/** Logic for deriving carrier identity from booking inputs. */
public class CarrierLocator implements PartyLocator {

  private PlatformService platformService;

  @Inject
  public CarrierLocator(PlatformService platformService) {
    this.platformService = platformService;
  }

  @Override
  public Party getParty(Contract input) {
    Party carrier = input.getCarrier();
    if (carrier == null) return null;

    if (!isNullOrEmpty(carrier.getPartyId())) {
      if (platformService.isValidInttraId(carrier.getPartyId())) {
        return input.getCarrier();
      } else {
        throw new IllegalArgumentException(
            String.format("Invalid carrierId: %s", carrier.getPartyId()));
      }
    } else if (!isNullOrEmpty(carrier.getPartyAlias())) {
      String carrierIdFromScac = platformService.resolveScac(carrier.getPartyAlias());
      if (!isNullOrEmpty(carrierIdFromScac)) {
        return new SimpleParty(PartyRole.Carrier, carrierIdFromScac);
      } else {
        BookerLocator bookerLocator = new BookerLocator(this.platformService);
        Party booker = bookerLocator.getParty(input);
        if(booker == null){
            throw new IllegalArgumentException(
                    String.format("Alias owned not resolved\found hence carrier resolution failed for:  %s", carrier.getPartyAlias()));
        }

        String carrierIdFromAlias =
            platformService.resolvePartyAlias(booker.getPartyId(), carrier.getPartyAlias());
        if (!isNullOrEmpty(carrierIdFromAlias)) {
          return new SimpleParty(PartyRole.Carrier, carrierIdFromAlias);
        } else {
          throw new IllegalArgumentException(
              String.format("Can't resolve carrier from partyAlias %s", carrier.getPartyAlias()));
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

package com.inttra.mercury.booking.service;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Carrier;

import javax.inject.Inject;

import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.PartyValidations;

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

    if (!isNullOrEmpty(party.getPartyId())) {
      return resolveInttraCompanyId(party.getPartyRole(), party.getPartyId());
    } else if (!isNullOrEmpty(party.getPartyAlias())) { //added if missed condition.
      if (party.getPartyRole() == Carrier) {
        Party resolvedParty = resolveCarrierScac(party.getPartyAlias());
        if (resolvedParty == null) {
          resolvedParty = resolveAlias(Carrier, party.getPartyAlias(), ownerId, PartyValidations.ERROR_221036);
        }
        return resolvedParty;
      } else {
        return resolveAlias(party.getPartyRole(), party.getPartyAlias(), ownerId, PartyValidations.ERROR_221037);
      }
    }
    return null;
  }

  // if party inttra company id is present, validate if the id is valid inttra company id or not
  private Party resolveInttraCompanyId(PartyRole partyRole, String inttraCompanyId) {
    NetworkParticipant networkParticipant = platformService.resolveInttraId(inttraCompanyId);
    if (networkParticipant != null) {
      return new SimpleParty(
          partyRole, networkParticipant.getInttraCompanyId(), networkParticipant.getName());
    } else {
      throw new IllegalArgumentException(
          messages.resolveMessage(
              PartyValidations.ERROR_215067,
              MessageSupport.newELContext(
                  "partyRole", partyRole.toString(), "partyId", inttraCompanyId)));
    }
  }

  // resolve carrier by scac if alias is provided
  private Party resolveCarrierScac(String scac) {
    NetworkParticipant networkParticipant = platformService.resolveScac(scac);
    if (networkParticipant != null) {
      return new SimpleParty(
          Carrier, networkParticipant.getInttraCompanyId(), networkParticipant.getName());
    } else {
      return null;
    }
  }

  // if party alias is present, resolve the alias to valid inttra company ID
  private Party resolveAlias(PartyRole partyRole, String alias, String ownerId, String messageKey) {
    NetworkParticipant networkParticipant = platformService.resolvePartyAlias(ownerId, alias);
    if (networkParticipant != null) {
      return new SimpleParty(
          partyRole, networkParticipant.getInttraCompanyId(), networkParticipant.getName());
    } else {
      throw new IllegalArgumentException(
          messages.resolveMessage(
              messageKey,
              MessageSupport.newELContext("partyRole", partyRole.toString(), "partyAlias", alias)));
    }
  }

  private Boolean isNullOrEmpty(String value) {
    return value == null || value.isEmpty();
  }
}

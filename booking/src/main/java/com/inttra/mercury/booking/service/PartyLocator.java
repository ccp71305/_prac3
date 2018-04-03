package com.inttra.mercury.booking.service;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Carrier;

import javax.inject.Inject;
import java.util.Optional;

import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import org.apache.commons.lang3.StringUtils;

import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.validation.PartyValidations;

/** Logic for deriving carrier identity from booking inputs. */
public class PartyLocator {

  private NetworkParticipantService networkParticipantService;
  private ParticipantsAliasService aliasService;

  @Inject
  public PartyLocator(NetworkParticipantServiceImpl participantService, ParticipantsAliasService aliasService) {
    this.networkParticipantService = participantService;
    this.aliasService = aliasService;
  }

  public Party resolveParty(Party party, String ownerId) {
    if (party == null) {
      return null;
    }

    if (StringUtils.isNotBlank(party.getPartyId())) {
      return resolveInttraCompanyId(party.getPartyRole(), party.getPartyId());
    } else if (StringUtils.isNotBlank(party.getPartyAlias())) { // added if missed condition.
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
    final Optional<NetworkParticipant> networkParticipantOptional = networkParticipantService
            .getByInttraCompanyId(inttraCompanyId);
    return networkParticipantOptional
        .map(networkParticipant ->
            new SimpleParty(partyRole, networkParticipant.getInttraCompanyId(), networkParticipant.getName()))
        .orElse(new SimpleParty(partyRole, null, null));
  }

  // resolve carrier by scac if alias is provided
  private Party resolveCarrierScac(String scac) {
    final Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByScacCode(scac);

    return networkParticipant.map( x -> {
      return new SimpleParty(Carrier, x.getInttraCompanyId(), x.getName());
    }).orElse(null);
  }

  // if party alias is present, resolve the alias to valid inttra company ID
  private Party resolveAlias(PartyRole partyRole, String alias, String ownerId, String messageKey) {
    //Need to revisit this, returning an empty party to capture missing PartyRole for later validations makes this an
    //implicit contract bound to cause bugs.
    final SimpleParty emptyParty = new SimpleParty(partyRole, null, null);
    final Optional<NetworkParticipant> networkParticipant = networkParticipantService
            .getByInttraCompanyId(ownerId);

    return networkParticipant
            .map(aliasOwner -> aliasService.getByAliasName(alias, aliasOwner.getId()).orElse(null))
            .map(a -> networkParticipantService.getByNetworkParticipantId(a.getRefId()).orElse(null))
            .map(x -> new SimpleParty(Carrier, x.getInttraCompanyId(), x.getName()))
            .orElse(emptyParty);

  }

  /** Given an alias, resolve it to a network participant. */
  public NetworkParticipant resolvePartyAlias(String aliasOwnerInttraId, String aliasName) {
    final Optional<NetworkParticipant> networkParticipant = networkParticipantService
            .getByInttraCompanyId(aliasOwnerInttraId);

    return networkParticipant.map(aliasOwner -> aliasService.getByAliasName(aliasName, aliasOwner.getId())
                    .map(alias -> networkParticipantService.getByNetworkParticipantId(alias.getRefId())
                            .orElseThrow(() -> new IllegalStateException()))
                    .orElse(null))
            .orElse(null);
  }
}

package com.inttra.mercury.booking.service;

import javax.inject.Inject;

import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.model.NetworkParticipant;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.PartyRole;

/**
 * Logic for deriving carrier identity from booking inputs.
 */
public class CarrierLocator implements PartyLocator {

	private PlatformService platformService;
	
	@Inject
	public CarrierLocator(PlatformService platformService) {
		this.platformService = platformService;
	}
	
	@Override
	public Party getParty(Input input) {
		return getParty(PartyRole.CARRIER, input.getCarrierId(), input.getSubmitterId());
	}
	
	public Party getParty(PartyRole partyRole, String partyId, String aliasOwnerInttraId) {
		if (partyId != null) {
			// see if it is a valid inttra ID
			NetworkParticipant networkParticipantFromInttraId = platformService.resolveInttraId(partyId);
			if (networkParticipantFromInttraId != null) {
				return new Party(partyRole, partyId, networkParticipantFromInttraId.getName());
			}
			else {
				NetworkParticipant networkParticipantFromScac = platformService.resolveScac(partyId);
				if (networkParticipantFromScac != null) {
					return new Party(partyRole, networkParticipantFromScac.getInttraCompanyId(), networkParticipantFromScac.getName());
				}
				else {
					if (aliasOwnerInttraId != null) {
						NetworkParticipant networkParticipantFromAlias = platformService.resolvePartyAlias(aliasOwnerInttraId, partyId);
						if (networkParticipantFromAlias != null) {
							return new Party(partyRole, networkParticipantFromAlias.getInttraCompanyId(), networkParticipantFromAlias.getName());
						}
						else {
							throw new IllegalArgumentException(String.format("Can't resolve partyRole %s from partyId %s", partyRole, partyId));
						}
					}
					else {
						throw new IllegalArgumentException(String.format("Can't resolve partyRole %s from partyId %s", partyRole, partyId));
					}
				}
			}
		}
		else {
			return null;
		}

	}

}

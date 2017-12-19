package com.inttra.mercury.booking.service;

import javax.inject.Inject;

import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.model.NetworkParticipant;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.PartyRole;

/**
 * Logic for deriving submitter identity from booking inputs.
 */
public class SubmitterLocator implements PartyLocator {
	
	public static final String INTTRA_ALIAS_OWNER = "1000";

	private PlatformService platformService;

	@Inject
	public SubmitterLocator(PlatformService platformService) {
		this.platformService = platformService;
	}
	
	@Override
	public Party getParty(Input input) {
		return getParty(PartyRole.SUBMITTER, input.getSubmitterId());
	}
	
	public Party getParty(PartyRole partyRole, String partyId) {
		if (partyId != null) {
			NetworkParticipant submitter = platformService.resolveInttraId(partyId);
			if (submitter != null) {
				return new Party(partyRole, partyId, submitter.getName());
			}
			else {
				NetworkParticipant submitterFromAlias = platformService.resolvePartyAlias(INTTRA_ALIAS_OWNER, partyId);
				if (submitterFromAlias != null) {
					return new Party(partyRole, submitterFromAlias.getInttraCompanyId(), submitterFromAlias.getName());
				}
				else {
					throw new IllegalArgumentException(String.format("Can't resolve partyRole %s from partyId %s", partyId));
				}
			}
		}
		else {
			return null;
		}
	}

}

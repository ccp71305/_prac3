package com.inttra.mercury.booking.service;

import javax.inject.Inject;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Party;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRoleType;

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
		String submitterId = input.getSubmitterId();
		if (submitterId != null) {
			if (platformService.isValidInttraId(submitterId)) {
				return new Party(PartyRoleType.SUBMITTER, submitterId);
			}
			else {
				String submitterIdFromAlias = platformService.resolvePartyAlias(INTTRA_ALIAS_OWNER, submitterId);
				if (submitterIdFromAlias != null) {
					return new Party(PartyRoleType.SUBMITTER, submitterIdFromAlias);
				}
				else {
					throw new IllegalArgumentException(String.format("Can't resolve submitter from partyId %s", submitterId));
				}
			}
		}
		else {
			return null;
		}
	}

}

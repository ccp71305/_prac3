package com.inttra.mercury.booking.service;

import java.util.Optional;

import javax.inject.Inject;

import com.inttra.mercury.booking.model.Input;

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
	public Optional<String> getParty(Input input) {
		Optional<String> submitterId = input.getSubmitterId();
		if (submitterId.isPresent()) {
			if (platformService.isValidInttraId(submitterId.get())) {
				return submitterId;
			}
			else {
				Optional<String> submitterAlias = platformService.resolvePartyAlias(INTTRA_ALIAS_OWNER, submitterId.get());
				if (submitterAlias.isPresent()) {
					return submitterAlias;
				}
				else {
					throw new IllegalArgumentException(String.format("Can't resolve submitter from partyId %s", submitterId));
				}
			}
		}
		else {
			return Optional.empty();
		}
	}

}

package com.inttra.mercury.booking.service;

import java.util.Optional;

import javax.inject.Inject;

import com.inttra.mercury.booking.model.Input;

/**
 * Logic for deriving submitter identity from booking inputs.
 */
public class SubmitterLocator implements PartyLocator {
	
	public static final String INTTRA_ALIAS_OWNER = "1000";

	private PlatformService ps;

	@Inject
	public SubmitterLocator(PlatformService ps) {
		this.ps = ps;
	}
	
	@Override
	public Optional<String> getParty(Input i) {
		Optional<String> submitterId = i.getSubmitterId();
		if (submitterId.isPresent()) {
			if (ps.isValidInttraId(submitterId.get())) {
				return submitterId;
			}
			else {
				throw new IllegalArgumentException(String.format("Invalid INTTRA id %s", submitterId));
			}
		}
		else {
			Optional<String> submitterAlias = i.getSubmitterAlias(); 
			if (submitterAlias.isPresent()) {
				submitterId =  ps.resolvePartyAlias(INTTRA_ALIAS_OWNER, submitterAlias.get());
				if (submitterId.isPresent()) {
					return submitterId;
				}
				else {
					throw new IllegalArgumentException(String.format("Can't resolve partner alias %s", i.getSubmitterAlias()));
				}
			}
			else {
				return Optional.empty();
			}
		}
	}

}

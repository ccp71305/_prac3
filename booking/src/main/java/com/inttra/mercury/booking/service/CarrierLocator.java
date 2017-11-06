package com.inttra.mercury.booking.service;

import java.util.Optional;

import javax.inject.Inject;

import com.inttra.mercury.booking.model.Input;

/**
 * Logic for deriving carrier identity from booking inputs.
 */
public class CarrierLocator implements PartyLocator {

	private PlatformService ps;
	
	@Inject
	public CarrierLocator(PlatformService ps) {
		this.ps = ps;
	}
	
	@Override
	public Optional<String> getParty(Input i) {
		Optional<String> carrierId = i.getCarrierId();
		if (carrierId.isPresent()) {
			// see if it is a valid inttra ID
			if (ps.isValidInttraId(carrierId.get())) {
				return carrierId;
			}
			else {
				Optional<String> scac = ps.resolveScac(carrierId.get());
				if (scac.isPresent()) {
					return scac;
				}
				else {
					if (i.getSubmitterId().isPresent()) {
						Optional<String> alias = ps.resolvePartyAlias(i.getSubmitterId().get(), carrierId.get());
						if (alias.isPresent()) {
							return alias;
						}
						else {
							throw new IllegalArgumentException(String.format("Can't resolve carrier from partyId %s", carrierId));
						}
					}
					else {
						throw new IllegalArgumentException(String.format("Can't resolve carrier from partyId %s", carrierId));
					}
				}
			}
		}
		else {
			return Optional.empty();
		}
	}

}

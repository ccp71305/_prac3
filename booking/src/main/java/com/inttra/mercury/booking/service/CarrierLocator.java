package com.inttra.mercury.booking.service;

import java.util.Optional;

import javax.inject.Inject;

import com.inttra.mercury.booking.model.Input;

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
	public Optional<String> getParty(Input input) {
		Optional<String> carrierId = input.getCarrierId();
		if (carrierId.isPresent()) {
			// see if it is a valid inttra ID
			if (platformService.isValidInttraId(carrierId.get())) {
				return carrierId;
			}
			else {
				Optional<String> scac = platformService.resolveScac(carrierId.get());
				if (scac.isPresent()) {
					return scac;
				}
				else {
					if (input.getSubmitterId().isPresent()) {
						Optional<String> alias = platformService.resolvePartyAlias(input.getSubmitterId().get(), carrierId.get());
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

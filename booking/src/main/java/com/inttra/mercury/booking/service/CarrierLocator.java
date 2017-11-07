package com.inttra.mercury.booking.service;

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
	public String getParty(Input input) {
		String carrierId = input.getCarrierId();
		if (carrierId != null) {
			// see if it is a valid inttra ID
			if (platformService.isValidInttraId(carrierId)) {
				return carrierId;
			}
			else {
				String scac = platformService.resolveScac(carrierId);
				if (scac != null) {
					return scac;
				}
				else {
					String submitterId = input.getSubmitterId(); 
					if (submitterId != null) {
						String alias = platformService.resolvePartyAlias(submitterId, carrierId);
						if (alias != null) {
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
			return null;
		}
	}

}

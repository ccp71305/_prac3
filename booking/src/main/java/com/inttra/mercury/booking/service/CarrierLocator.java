package com.inttra.mercury.booking.service;

import javax.inject.Inject;

import com.inttra.mercury.booking.model.Input;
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
		String carrierId = input.getCarrierId();
		if (carrierId != null) {
			// see if it is a valid inttra ID
			if (platformService.isValidInttraId(carrierId)) {
				return new Party(PartyRole.CARRIER, carrierId);
			}
			else {
				String carrierIdFromScac = platformService.resolveScac(carrierId);
				if (carrierIdFromScac != null) {
					return new Party(PartyRole.CARRIER, carrierIdFromScac);
				}
				else {
					String submitterId = input.getSubmitterId(); 
					if (submitterId != null) {
						String carrierIdFromAlias = platformService.resolvePartyAlias(submitterId, carrierId);
						if (carrierIdFromAlias != null) {
							return new Party(PartyRole.CARRIER, carrierIdFromAlias);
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

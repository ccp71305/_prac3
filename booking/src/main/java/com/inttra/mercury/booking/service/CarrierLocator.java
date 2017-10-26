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
			if (ps.isValidInttraId(carrierId.get())) {
				return carrierId;
			}
			else {
				throw new IllegalArgumentException(String.format("Invalid INTTRA id %s", carrierId.get()));
			}
		}
		else {
			Optional<String> carrierScac = i.getCarrierScac();
			if (carrierScac.isPresent()) {
				carrierId = ps.resolveScac(carrierScac.get());
				if (carrierId.isPresent()) {
					return carrierId;
				}
				else {
					throw new IllegalArgumentException(String.format("Can't resolve carrier from SCAC %s", carrierScac));
				}
			}
			else {
				return Optional.empty();
			}
		}
	}

}

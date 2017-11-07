package com.inttra.mercury.booking.service;

import java.security.Principal;
import java.util.Optional;

public class PlatformServiceImpl implements PlatformService {

	public PlatformServiceImpl() {
		super();
	}

	@Override
	public Optional<String> getOrganization(Principal actor) {
		return Optional.empty();
	}

	@Override
	public Optional<String> resolvePartyAlias(String aliasOwner, String alias) {
		return Optional.empty();
	}

	@Override
	public Optional<String> resolveScac(String scac) {
		return Optional.empty();
	}

	@Override
	public boolean isValidInttraId(String inttraId) {
		return true;
	}

	@Override
	public boolean bookingRelationshipExists(String carrierId, String carrierCounterPartyId) {
		return false;
	}

}

package com.inttra.mercury.booking.service;

import java.security.Principal;

public class PlatformServiceImpl implements PlatformService {

	public PlatformServiceImpl() {
		super();
	}

	@Override
	public String getOrganization(Principal actor) {
		return null;
	}

	@Override
	public String resolvePartyAlias(String aliasOwner, String alias) {
		return null;
	}

	@Override
	public String resolveScac(String scac) {
		return null;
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

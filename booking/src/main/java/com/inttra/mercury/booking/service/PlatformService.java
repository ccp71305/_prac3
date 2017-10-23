package com.inttra.mercury.booking.service;

import java.security.Principal;

/**
 * Interfaces to Mercury services.
 */
public interface PlatformService {

	/**
	 * Given a Principal, return the INTTRA ID of their organization.
	 */
	String getOrganization(Principal p);
	
	/**
	 * Given a Party alias, resolve it to an INTTRA ID
	 */
	String resolvePartyAlias(String aliasOwner, String partyAlias);
	
}

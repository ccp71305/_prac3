package com.inttra.mercury.booking.service;

import java.security.Principal;
import java.util.Optional;

/**
 * Interfaces to Mercury services.
 */
public interface PlatformService {

	/**
	 * Given a Principal, return the INTTRA ID of their organization.
	 */
	Optional<String> getOrganization(Principal actor);
	
	/**
	 * Given an alias, resolve it to an INTTRA ID.
	 */
	Optional<String> resolvePartyAlias(String aliasOwner, String alias);
	
	/**
	 * Given a SCAC, resolve it to an INTTRA ID.
	 */
	Optional<String> resolveScac(String scac);
	
	/**
	 * Indicate whether the supplied string is a valid INTTRA ID.
	 */
	boolean isValidInttraId(String inttraId);
	
	/**
	 * Indicate whether a shipper or forwarder can book with the indicated carrier.
	 */
	boolean bookingRelationshipExists(String carrierId, String carrierCounterPartyId);
	
}

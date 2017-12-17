package com.inttra.mercury.booking.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.client.NetworkParticipantServiceClient;
import com.inttra.mercury.booking.model.Alias;
import com.inttra.mercury.booking.model.NetworkParticipant;

/**
 * Interfaces to Mercury services.
 */
public class PlatformService {

	private NetworkParticipantServiceClient networkParticipantServiceClient;
	
	@Inject
	public PlatformService(NetworkParticipantServiceClient networkParticipantServiceClient) {
		this.networkParticipantServiceClient = networkParticipantServiceClient;
	}
	
	/**
	 * Given an InttraPrincipal, return their organization, and parent if present.
	 */
	public List<NetworkParticipant> getOrganizationPath(InttraPrincipal actor) {
		List<NetworkParticipant> organizations = new ArrayList<NetworkParticipant>();
		NetworkParticipant org = networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(String.valueOf(actor.getCompanyId()));
		while (org != null) {
			organizations.add(org);
			if (org.getGlobalParentId() != null) {
				org = networkParticipantServiceClient.getNetworkParticipant(org.getGlobalParentId());
			}
			else {
				break;
			}
		}
		return organizations;
	}
	
	/**
	 * Given an InttraPrincipal, return their organization and all children, if any.
	 */
	public List<NetworkParticipant> getOrganizations(InttraPrincipal actor) {
		NetworkParticipant org = networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(String.valueOf(actor.getCompanyId()));
		if (org != null) {
			List<NetworkParticipant> orgs = new ArrayList<NetworkParticipant>();
			orgs.add(org);
			orgs.addAll(networkParticipantServiceClient.getNetworkParticipantsByParentId(org.getId()));
			return orgs;
		}
		else {
			return Collections.emptyList();
		}
	}
	
	/**
	 * Given an alias, resolve it to an INTTRA ID.
	 */
	public String resolvePartyAlias(String aliasOwnerInttraId, String alias) {
		NetworkParticipant aliasOwner = networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(aliasOwnerInttraId);
		if (aliasOwner != null) {
			Alias a = networkParticipantServiceClient.getAlias(String.valueOf(aliasOwner.getId()), alias);
			if (a != null) {
				NetworkParticipant referencedNetworkParticipant = networkParticipantServiceClient.getNetworkParticipant(a.getRefId());
				if (referencedNetworkParticipant != null) {
					return referencedNetworkParticipant.getInttraCompanyId();
				}
				else {
					throw new IllegalStateException();
				}
			}
			else {
				return null;
			}
		}
		else {
			return null;
		}
	}
	
	/**
	 * Given a SCAC, resolve it to an INTTRA ID.
	 */
	public String resolveScac(String scac) {
		NetworkParticipant networkParticipant = networkParticipantServiceClient.getNetworkParticipantByScac(scac);
		if (networkParticipant != null) {
			return networkParticipant.getInttraCompanyId();
		}
		else {
			return null;
		}
	}
	
	/**
	 * Indicate whether the supplied string is a valid INTTRA ID.
	 */
	public boolean isValidInttraId(String inttraId) {
		NetworkParticipant networkParticipant = networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(inttraId);
		return networkParticipant != null;
	}
	
	/**
	 * Indicate whether a shipper or forwarder can book with the indicated carrier.
	 */
	boolean bookingRelationshipExists(String carrierId, String carrierCounterPartyId) {
		return false;
	}
	
}

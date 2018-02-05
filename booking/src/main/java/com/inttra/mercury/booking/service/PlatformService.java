package com.inttra.mercury.booking.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.service.cache.NetworkParticipantServiceCache;
import com.inttra.mercury.booking.client.NetworkParticipantServiceClient;
import com.inttra.mercury.booking.model.Common.Artifacts.Alias;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.inject.Inject;

/** Interfaces to Mercury services. */
public class PlatformService {

    private NetworkParticipantServiceClient networkParticipantServiceClient;
    private final NetworkParticipantServiceCache networkParticipantServiceCache;

    @Inject
    public PlatformService(final NetworkParticipantServiceClient networkParticipantServiceClient,
                           final NetworkParticipantServiceCache networkParticipantServiceCache) {
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.networkParticipantServiceCache = networkParticipantServiceCache;
    }

    /** Given an InttraPrincipal, return their organization, and parent if present. */
    public List<NetworkParticipant> getOrganizationPath(InttraPrincipal actor) {
        return getOrganizationPath(String.valueOf(actor.getCompanyId()));
    }

    /** Given an INTTRA ID, return their organization and parent if present. */
    public List<NetworkParticipant> getOrganizationPath(String inttraId) {
        List<NetworkParticipant> organizations = new ArrayList<>();
        NetworkParticipant org = resolveInttraId(inttraId);
        while (org != null) {
            organizations.add(org);
            if (org.getGlobalParentId() != null) {
                org = networkParticipantServiceClient.getNetworkParticipant(org.getGlobalParentId());
            } else {
                break;
            }
        }
        return organizations;
    }

    /** Given an InttraPrincipal, return their organization and all children, if any. */
    public List<NetworkParticipant> getOrganizations(InttraPrincipal actor) {
        return getOrganizations(String.valueOf(actor.getCompanyId()));
    }

    /** Given an INTTRA ID, return the organization and all children, if any. */
    public List<NetworkParticipant> getOrganizations(String inttraId) {
        NetworkParticipant org = resolveInttraId(inttraId);
        if (org != null) {
            List<NetworkParticipant> orgs = new ArrayList<>();
            orgs.add(org);
            orgs.addAll(networkParticipantServiceClient.getNetworkParticipantsByParentId(org.getId()));
            return orgs;
        } else {
            return Collections.emptyList();
        }
    }

    /** Given an alias, resolve it to a network participant. */
    public NetworkParticipant resolvePartyAlias(String aliasOwnerInttraId, String alias) {
        NetworkParticipant aliasOwner = resolveInttraId(aliasOwnerInttraId);
        if (aliasOwner != null) {
            Alias a = networkParticipantServiceClient.getAlias(String.valueOf(aliasOwner.getId()), alias);
            if (a != null) {
                NetworkParticipant referencedNetworkParticipant =
                    networkParticipantServiceClient.getNetworkParticipant(a.getRefId());
                if (referencedNetworkParticipant != null) {
                    return referencedNetworkParticipant;
                } else {
                    throw new IllegalStateException();
                }
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    /** Given a SCAC, resolve it to a network participant. */
    public NetworkParticipant resolveScac(String scac) {
        return networkParticipantServiceClient.getNetworkParticipantByScac(scac);
    }

    /** Given an INTTRA ID, resolve it to a network participant. */
    public NetworkParticipant resolveInttraId(String inttraCompanyId) {
       return networkParticipantServiceCache.getNetworkParticipantByInttraCompanyId(inttraCompanyId).orElse(null);
    }

    /** Indicate whether a shipper or forwarder can book with the indicated carrier. */
    public boolean bookingRelationshipExists(String carrierInttraId, String counterPartyInttraId) {

        List<NetworkParticipant> carrierPath = getOrganizationPath(carrierInttraId);

        List<NetworkParticipant> counterPartyPath = getOrganizationPath(counterPartyInttraId);

        // starting with the counterParty, check that it is connected to either the carrier
        // directly, or to any of its parents

        for (NetworkParticipant counterParty : counterPartyPath) {

            Map<Integer, Boolean> connections =
                networkParticipantServiceClient.verifyConnection(
                    counterParty.getId(),
                    carrierPath.stream().map(x -> x.getId()).collect(Collectors.toSet()));

            if (connections.values().contains(Boolean.TRUE)) {
                return true;
            }
        }

        return false;
    }
}

package com.inttra.mercury.booking.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.booking.networkservices.connections.ConnectionsService;
import com.inttra.mercury.booking.networkservices.connections.model.ConnectionType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.participant.model.ModuleType;
import com.inttra.mercury.util.CollectionSupport;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Interfaces to Mercury services. */
public class PlatformService {

    private final NetworkParticipantService networkParticipantService;

    private final ParticipantsAliasService participantsAliasService;

    private final ConnectionsService connectionsService;

    @Inject
    public PlatformService(
            final NetworkParticipantServiceImpl networkParticipantService,
            final ParticipantsAliasService participantsAliasService,
            final ConnectionsService connectionsService) {
        this.networkParticipantService = networkParticipantService;
        this.participantsAliasService = participantsAliasService;
        this.connectionsService = connectionsService;
    }

    /** Given an InttraPrincipal, return their organization, and parent if present. */
    public List<NetworkParticipant> getOrganizationPath(InttraPrincipal actor) {
        return getOrganizationPath(String.valueOf(actor.getCompanyId()));
    }

    /** Given an INTTRA ID, return their organization and parent if present. */
    public List<NetworkParticipant> getOrganizationPath(String inttraId) {
        final List<NetworkParticipant> organizations = new ArrayList<>();

        Optional<NetworkParticipant> orgOptional = resolveInttraId(inttraId);
        while (orgOptional.isPresent()) {
            final NetworkParticipant org = orgOptional.get();
            organizations.add(org);
            if (org.getGlobalParentId() != null) {
                orgOptional = networkParticipantService.getByNetworkParticipantId(org.getGlobalParentId());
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

    /**
     * Given an INTTRA ID, return the organization and all children, if any.
     */
    public List<NetworkParticipant> getOrganizations(String inttraId) {
        return resolveInttraId(inttraId)
            .map(org -> {
                final List<NetworkParticipant> orgs = new ArrayList<NetworkParticipant>() {{
                    add(org);
                    addAll(networkParticipantService.getParticipantsByParentId(org.getId()));
                }};
                return orgs;
            })
            .orElse(Collections.emptyList());
    }

    /** Given an alias, resolve it to a network participant. */
    public NetworkParticipant resolvePartyAlias(String aliasOwnerInttraId, String aliasName) {
        return resolveInttraId(aliasOwnerInttraId)
            .map(aliasOwner -> participantsAliasService.getByAliasName(aliasName, aliasOwner.getId())
            .map(alias -> networkParticipantService.getByNetworkParticipantId(alias.getRefId())
            .orElseThrow(() -> new IllegalStateException()))
            .orElse(null))
            .orElse(null);
    }

    /** Given a SCAC, resolve it to a network participant. */
    public NetworkParticipant resolveScac(String scac) {
        return networkParticipantService.getByScacCode(scac).orElse(null);
    }

    /** Given an INTTRA ID, resolve it to a network participant. */
    public Optional<NetworkParticipant> resolveInttraId(String inttraCompanyId) {
       return networkParticipantService.getByInttraCompanyId(inttraCompanyId);
    }

    /** Indicate whether a shipper or forwarder can book with the indicated carrier. */
    public boolean bookingRelationshipExists(String carrierInttraId, String counterPartyInttraId) {

        final List<NetworkParticipant> carrierPath = getOrganizationPath(carrierInttraId);
        final List<NetworkParticipant> counterPartyPath = getOrganizationPath(counterPartyInttraId);
        // starting with the counterParty, check that it is connected to either the carrier
        // directly, or to any of its parents
        for (NetworkParticipant counterParty : counterPartyPath) {
            final Set<Integer> targetNetworkParticipantIds = carrierPath.stream()
                    .map(x -> x.getId())
                    .collect(Collectors.toSet());
            final Map<Integer, Boolean> connections =
                connectionsService.verify(counterParty.getId(), ConnectionType.CARRIER, ModuleType.Booking, targetNetworkParticipantIds);

            if (connections.values().contains(true)) {
                return true;
            }
        }

        return false;
    }
}

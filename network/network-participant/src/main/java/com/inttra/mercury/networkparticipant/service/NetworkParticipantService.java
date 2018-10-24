package com.inttra.mercury.networkparticipant.service;

import com.amazonaws.util.CollectionUtils;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.*;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;

public class NetworkParticipantService {
    public static final String STATUS_ACTIVE = "Active";
    public static final String ENTITLEMENT_ALREADY_EXISTS_ERROR_MSG = "Entitlement Already Exists";
    private final NetworkParticipantDao networkParticipantDao;
    private final EntitlementsDao entitlementsDao;


    @Inject
    public NetworkParticipantService(NetworkParticipantDao networkParticipantDao, EntitlementsDao entitlementsDao) {
        this.networkParticipantDao = networkParticipantDao;
        this.entitlementsDao = entitlementsDao;
    }

    public Optional<NetworkParticipant> findNetworkParticipant(final int inttraCompanyId) {
        final Identifier<NetworkParticipantIdentifierType> identifier = new Identifier<>();
        identifier.setType(NetworkParticipantIdentifierType.inttraCompanyId);
        identifier.setValue(String.valueOf(inttraCompanyId));

        final List<NetworkParticipant> results = networkParticipantDao.getNetworkParticipant(null,null,null, null,
                Collections.singletonList(identifier), null, null, true);
        if (CollectionUtils.isNullOrEmpty(results)) {
            return Optional.empty();
        }
        return Optional.of(results.get(0));
    }

    public Optional<NetworkParticipant> getNetworkParticipantById(Integer networkParticipantId) {
        List<NetworkParticipant> networkParticipants = networkParticipantDao.getNetworkParticipants(singletonList(networkParticipantId));
        if (networkParticipants.size() < 1) {
            return Optional.empty();
        }
        return Optional.of(networkParticipants.get(0));
    }

    public List<NetworkParticipant> getNetworkParticipants(List<Integer> networkParticipantIds) {
        if (networkParticipantIds.isEmpty()) {
            return emptyList();
        }
        return networkParticipantDao.getNetworkParticipants(networkParticipantIds);
    }

    public NetworkParticipant addNetworkParticipant(NetworkParticipant participant) {
        if (Strings.isNullOrEmpty(participant.getStatus())) {
            participant.setStatus(STATUS_ACTIVE);
        }

        Optional<Identifier<NetworkParticipantIdentifierType>> companyIdentifier =
                participant.getIdentifier().stream().filter(identifier -> "inttraCompanyId".equals(identifier.getType().name())).findFirst();

        if (companyIdentifier.isPresent()) {
            if(participant.getInttraCompanyId() == null || participant.getInttraCompanyId().equals(0)) {
                participant.setInttraCompanyId(Integer.parseInt(companyIdentifier.get().getValue()));
            } else {
                if (!participant.getInttraCompanyId().equals(Integer.parseInt(companyIdentifier.get().getValue()))) {
                    throw new WebApplicationException(Response.Status.BAD_REQUEST);
                }
            }
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        return networkParticipantDao.addNetworkParticipant(participant);
    }

    public List<NetworkParticipant> searchNetworkParticipant(String globalId, String name,
                                                             String inttraCompanyId, String carrierId, String scacCode,
                                                             String networkFunctionCode, Integer globalParentId,
                                                             boolean includeInactive) {
        List<Identifier<NetworkParticipantIdentifierType>> identifiers = new ArrayList<>();

        if (!Strings.isNullOrEmpty(carrierId)) {
            Identifier<NetworkParticipantIdentifierType> identifier2 = new Identifier<>();
            identifier2.setType(NetworkParticipantIdentifierType.carrierId);
            identifier2.setValue(carrierId);
            identifiers.add(identifier2);
        }

        if (!Strings.isNullOrEmpty(scacCode)) {
            Identifier<NetworkParticipantIdentifierType> identifier3 = new Identifier<>();
            identifier3.setType(NetworkParticipantIdentifierType.scacCode);
            identifier3.setValue(scacCode);
            identifiers.add(identifier3);
        }

        List<NetworkFunction> networkFunctions = new ArrayList<>();

        if (!Strings.isNullOrEmpty(networkFunctionCode)) {
            try {
                NetworkFunction networkFunction = NetworkFunction.builder().functionCode(NetworkFunctionCodeType.valueOf(networkFunctionCode)).build();
                networkFunctions.add(networkFunction);
            } catch (IllegalArgumentException e) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        }

        String status = null;

        if ((!includeInactive)) {
            status = STATUS_ACTIVE;
        }

        Integer inttraCompany = null;
        try {
            if (!Strings.isNullOrEmpty(inttraCompanyId)) {
                inttraCompany = Integer.parseInt(inttraCompanyId);
                if (inttraCompany.equals(0)) {
                    throw new WebApplicationException(Response.Status.BAD_REQUEST);
                }
            }
        } catch (NumberFormatException nfe) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        return networkParticipantDao.getNetworkParticipant(inttraCompany, globalId, name, status, identifiers,
                networkFunctions, globalParentId, includeInactive);
    }

    public NetworkParticipant upsertNetworkParticipant(NetworkParticipant participant) {
        return networkParticipantDao.upsertNetworkParticipant(participant);
    }

    public static int getGlobalParentId(NetworkParticipant participant) {
        return participant.getGlobalParentId() == null ? participant.getId() : participant.getGlobalParentId();
    }

    public void deleteNetworkParticipant(int id) {
        networkParticipantDao.deleteNetworkParticipant(id);
    }

    public List<Entitlement> getEntitlements(int networkParticipantId) {
        return entitlementsDao.getEntitlements(networkParticipantId);
    }

    public void addEntitlement(Entitlement entitlement) {
        List<Entitlement> entitlements = getEntitlements(entitlement.getNetworkParticipantId());

        for (Entitlement existingEntitlement : entitlements) {
            if (existingEntitlement.getModule().equals(entitlement.getModule())) {
                throw new WebApplicationException(ENTITLEMENT_ALREADY_EXISTS_ERROR_MSG, Response.Status.BAD_REQUEST);
            }
        }

        entitlementsDao.addEntitlement(entitlement);
    }

    public void migrateModule(ParticipantModule participantModule) {
        networkParticipantDao.migrateModule(participantModule);
    }

    public void unmigrateModule(int id, String module) {
        networkParticipantDao.unmigrateModule(id, module);
    }
}

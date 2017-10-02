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
import java.util.List;
import java.util.Optional;

import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;

public class NetworkParticipantService {
    public static final String STATUS_ACTIVE = "Active";
    private final NetworkParticipantDao networkParticipantDao;
    private final EntitlementsDao entitlementsDao;


    @Inject
    public NetworkParticipantService(NetworkParticipantDao networkParticipantDao, EntitlementsDao entitlementsDao) {
        this.networkParticipantDao = networkParticipantDao;
        this.entitlementsDao = entitlementsDao;
    }

    public Optional<NetworkParticipant> findNetworkParticipant(final int inttraCompanyId) {
        // Find filters/ searches on only 'Active' Participants
        final NetworkParticipant modelParticipant = createNetworkParticipantWithInttraCompanyId(inttraCompanyId);
        final List<NetworkParticipant> results = networkParticipantDao.getNetworkParticipant(modelParticipant);
        if (CollectionUtils.isNullOrEmpty(results)) {
            return Optional.empty();
        }
        return Optional.of(results.get(0));
    }

    private NetworkParticipant createNetworkParticipantWithInttraCompanyId(final Integer inttraCompanyId) {
        final NetworkParticipant modelParticipant = new NetworkParticipant();
        modelParticipant.setStatus(STATUS_ACTIVE);
        final Identifier<NetworkParticipantIdentifierType> tIdentifier = new Identifier<>();
        tIdentifier.setType(NetworkParticipantIdentifierType.inttraCompanyId);
        tIdentifier.setValue(String.valueOf(inttraCompanyId));
        modelParticipant.setIdentifier(ImmutableList.of(tIdentifier));
        return modelParticipant;
    }

    public NetworkParticipant getNetworkParticipantById(Integer networkParticipantId) {
        List<NetworkParticipant> networkParticipants = networkParticipantDao.getNetworkParticipants(singletonList(networkParticipantId));
        if (networkParticipants.size() < 1) {
            throw new NotFoundException("No network participant for given id: " + networkParticipantId);
        }
        return networkParticipants.get(0);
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
        return networkParticipantDao.addNetworkParticipant(participant);
    }

    public List<NetworkParticipant> searchNetworkParticipant(String globalId, String name, String name1, String name2, String status, String inttraCompanyId, String carrierId, String scacCode, String networkFunctionCode, Integer globalParentId) {
        return networkParticipantDao.getNetworkParticipant(buildNetworkParticipant(globalId, name, name1, name2, status, inttraCompanyId, carrierId, scacCode, networkFunctionCode, globalParentId));
    }

    public List<NetworkParticipant> getAllActiveNetworkParticipants() {
        return networkParticipantDao.getAllActiveNetworkParticipants();
    }

    public NetworkParticipant upsertNetworkParticipant(NetworkParticipant participant) {
        return networkParticipantDao.upsertNetworkParticipant(participant);
    }

    public static int getGlobalParentId(NetworkParticipant participant) {
        return participant.getGlobalParentId() == null ? participant.getId() : participant.getGlobalParentId();
    }

    private static NetworkParticipant buildNetworkParticipant(String globalId, String name, String name1, String name2,
                                                             String status, String inttraCompanyId, String carrierId,
                                                             String scacCode, String networkFunctionCode, Integer globalParentId) {

        List<Identifier<NetworkParticipantIdentifierType>> identifiers = new ArrayList<>();

        if (!Strings.isNullOrEmpty(inttraCompanyId)) {
            Identifier<NetworkParticipantIdentifierType> identifier1 = new Identifier<>();
            identifier1.setType(NetworkParticipantIdentifierType.inttraCompanyId);
            identifier1.setValue(inttraCompanyId);
            identifiers.add(identifier1);
        }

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

        if (Strings.isNullOrEmpty(status)) {
            status = STATUS_ACTIVE;
        }

        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setGlobalId(globalId);
        networkParticipant.setGlobalParentId(globalParentId);
        networkParticipant.setName(name);
        networkParticipant.setName1(name1);
        networkParticipant.setName2(name2);
        networkParticipant.setStatus(status);
        networkParticipant.setIdentifier(identifiers);
        networkParticipant.setNetworkFunction(networkFunctions);

        return networkParticipant;
    }

    public void deleteNetworkParticipant(int id) {
        networkParticipantDao.deleteNetworkParticipant(id);
    }

    public List<Entitlement> getEntitlements(int networkParticipantId) {
        return entitlementsDao.getEntitlements(networkParticipantId);
    }
}

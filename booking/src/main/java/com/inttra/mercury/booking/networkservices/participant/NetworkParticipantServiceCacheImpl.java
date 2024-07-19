package com.inttra.mercury.booking.networkservices.participant;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.participant.model.ParticipantHierarchy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class NetworkParticipantServiceCacheImpl implements NetworkParticipantService {

    private final NetworkParticipantServiceImpl networkParticipantService;
    private final ServiceCache<String, NetworkParticipant> companyIdToParticipantCache;
    private final ServiceCache<String, List<ParticipantHierarchy>> companyIdToChidrenCache;

    @Inject
    public NetworkParticipantServiceCacheImpl(
        NetworkParticipantServiceImpl networkParticipantService,
        @Named(LocalCacheModule.PARTICIPANT_CACHE) ServiceCache<String, NetworkParticipant> companyIdToParticipantCache,
        @Named(LocalCacheModule.PARTICIPANT_CHILDREN_CACHE) ServiceCache<String, List<ParticipantHierarchy>> companyIdToChildrenCache) {

        this.networkParticipantService = networkParticipantService;
        this.companyIdToParticipantCache = companyIdToParticipantCache;
        this.companyIdToChidrenCache = companyIdToChildrenCache;
    }

    @Override
    public List<NetworkParticipant> getNetworkParticipants(NetworkParticipantQuery query) {
        return networkParticipantService.getNetworkParticipants(query);
    }

    @Override
    public Optional<NetworkParticipant> getByNetworkParticipantId(int networkParticipantId) {
        return networkParticipantService.getByNetworkParticipantId(networkParticipantId);
    }

    @Override
    public Optional<NetworkParticipant> getByScacCode(String scacCode) {
        return networkParticipantService.getByScacCode(scacCode);
    }

    @Override
    public Optional<NetworkParticipant> getByInttraCompanyId(String inttraCompanyId) {
        if (inttraCompanyId == null || inttraCompanyId.length() == 0 || !StringUtils.isNumeric(inttraCompanyId)) {
            return Optional.empty();
        }
        return companyIdToParticipantCache.getValue(inttraCompanyId);
    }

    @Override
    public List<NetworkParticipant> getParticipantsByParentId(Integer networkParticipantId) {
        return networkParticipantService.getParticipantsByParentId(networkParticipantId);
    }

    @Override
    public List<NetworkParticipant> getOrganizations(String inttraId) {
        return networkParticipantService.getOrganizations(inttraId);
    }

    @Override
    public Optional<List<ParticipantHierarchy>> getAllChildren(String inttraCompanyId){
        if (inttraCompanyId == null || inttraCompanyId.length() == 0 || !StringUtils.isNumeric(inttraCompanyId)) {
            return Optional.empty();
        }
        return companyIdToChidrenCache.getValue(inttraCompanyId);
    }
}

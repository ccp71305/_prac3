package com.inttra.mercury.cam.supply.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import com.inttra.mercury.cam.supply.model.Supply;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.Optional;

@Singleton
public class SupplyService {
    private final SupplyDao supplyDao;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;

    @Inject
    public SupplyService(SupplyDao supplyDao, NetworkParticipantServiceClient networkParticipantServiceClient) {
        this.supplyDao = supplyDao;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
    }

    public List<Supply> find(Integer inttraCompanyId, YearAndWeek from, YearAndWeek to) throws NetworkParticipantNotFoundException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        // not yet implemented
        return ImmutableList.of();
    }

    public Optional<List<Supply>> save(Integer inttraCompanyId, List<Supply> supplies) throws NetworkParticipantNotFoundException {
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        supplies.forEach(f -> f.setGlobalParticipantId(globalParticipantId));
        return Optional.of(supplyDao.saveAll(supplies));
    }
}

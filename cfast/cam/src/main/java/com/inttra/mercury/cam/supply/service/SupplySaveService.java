package com.inttra.mercury.cam.supply.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

@Singleton
public class SupplySaveService {
    private final SupplyDao supplyDao;
    private final SupplyFactory supplyFactory;
    private final ContractTrackerService contractTrackerService;

    @Inject
    public SupplySaveService(SupplyDao supplyDao,
                             SupplyFactory supplyFactory,
                             ContractTrackerService contractTrackerService) {

        this.supplyDao = supplyDao;
        this.supplyFactory = supplyFactory;
        this.contractTrackerService = contractTrackerService;
    }

    public List<Supply> save(TenantContext tenantContext, MultiSupply multiSupply) throws ValidationException, NetworkParticipantNotFoundException {
        final List<Supply> supplies = supplyFactory.createSupplies(tenantContext, multiSupply);

        final List<Supply> savedSupplies = supplyDao.saveAll(supplies);

        contractTrackerService.saveAllSupplyTrackers(savedSupplies);
        return savedSupplies;
    }

    public Supply save(TenantContext tenantContext, Supply supply) throws ValidationException, NetworkParticipantNotFoundException {
        final Supply savedSupply = supplyDao.save(supply);

        contractTrackerService.saveAllSupplyTrackers(ImmutableList.of(savedSupply));
        return savedSupply;
    }
}

package com.inttra.mercury.cam.supply.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.service.ContractTrackerService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.Supply;

import java.util.List;

import static java.util.Collections.singletonList;
import static java.util.stream.Collectors.toList;

@Singleton
public final class SupplySaveService {
    private final SupplySaver supplySaver;
    private final ContractTrackerService contractTrackerService;
    private final SupplyFactory supplyFactory;
    private final SupplyOutboundEnricher supplyOutboundEnricher;

    @Inject
    public SupplySaveService(SupplySaver supplySaver,
                             ContractTrackerService contractTrackerService,
                             SupplyFactory supplyFactory,
                             SupplyOutboundEnricher supplyOutboundEnricher) {
        this.supplySaver = supplySaver;
        this.contractTrackerService = contractTrackerService;
        this.supplyFactory = supplyFactory;
        this.supplyOutboundEnricher = supplyOutboundEnricher;
    }

    public MultiSupplySaveResult saveOrUpdateQuantity(TenantContext tenantContext, MultiSupply multiSupply) {
        List<Supply> supplies = supplyFactory.createSupplies(tenantContext, multiSupply);
        List<SupplySaveResult> supplySaveResults = supplies.stream()
                .map(supply -> saveAndPostProcess(tenantContext, supply))
                .map(savedSupply -> SupplySaveResult.success(savedSupply.getYearAndWeek(), savedSupply))
                .collect(toList());
        return MultiSupplySaveResult.success(supplySaveResults);
    }

    public Supply saveOrUpdateQuantity(TenantContext tenantContext, Supply supply) {
        Supply supplyToSave = supplyFactory.createSupply(tenantContext, supply);
        return saveAndPostProcess(tenantContext, supplyToSave);
    }

    private Supply saveAndPostProcess(TenantContext tenantContext, Supply supply) {
        Supply savedSupply = supplySaver.saveOrUpdateQuantity(tenantContext, supply);
        contractTrackerService.saveAllSupplyTrackers(singletonList(savedSupply));
        supplyOutboundEnricher.enrich(savedSupply);
        return savedSupply;
    }
}

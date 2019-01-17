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
        try {
            List<Supply> suppliesToSave = supplyFactory.createSupplies(tenantContext, multiSupply);
            return MultiSupplySaveResult.success(
                    suppliesToSave.stream()
                            .map(supplyToSave -> saveAndPostProcess(tenantContext, supplyToSave))
                            .collect(toList())
            );
        } catch (Exception ex) {
            return MultiSupplySaveResult.failure(singletonList(ex.getMessage()));
        }
    }

    public SupplySaveResult saveOrUpdateQuantity(TenantContext tenantContext, Supply supply) {
        try {
            Supply supplyToSave = supplyFactory.createSupply(tenantContext, supply);
            return saveAndPostProcess(tenantContext, supplyToSave);
        } catch (Exception ex) {
            return SupplySaveResult.failure(supply.getYearAndWeek(), supply.getRateType(),
                    supply.getPort().getLocationId(), singletonList(ex.getMessage()));
        }
    }

    private SupplySaveResult saveAndPostProcess(TenantContext tenantContext, Supply supply) {
        try {
            Supply savedSupply = supplySaver.saveOrUpdateQuantity(tenantContext, supply);
            contractTrackerService.saveAllSupplyTrackers(singletonList(savedSupply));
            supplyOutboundEnricher.enrich(savedSupply);
            return SupplySaveResult.success(supply.getYearAndWeek(), supply.getRateType(),
                    supply.getPort().getLocationId(), savedSupply);
        } catch (Exception ex) {
            return SupplySaveResult.failure(supply.getYearAndWeek(), supply.getRateType(),
                    supply.getPort().getLocationId(), singletonList(ex.getMessage()));
        }
    }
}

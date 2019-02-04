package com.inttra.mercury.cam.supply.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.exceptions.CannotDeleteSupplyException;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyHeader;
import com.inttra.mercury.cam.supply.model.SupplyHeaderMapper;
import com.inttra.mercury.cam.supply.persistence.SupplySearcher;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Singleton
public final class SupplyByHeaderDeleter {
    private final SupplySearcher supplySearcher;
    private final SupplyHeaderMapper supplyHeaderMapper;
    private final SupplyService supplyService;

    @Inject
    public SupplyByHeaderDeleter(SupplySearcher supplySearcher,
                                 SupplyHeaderMapper supplyHeaderMapper,
                                 SupplyService supplyService) {
        this.supplyService = supplyService;
        this.supplySearcher = supplySearcher;
        this.supplyHeaderMapper = supplyHeaderMapper;
    }

    public void deleteByHeader(TenantContext tenantContext, Supply supply) {
        SupplyHeader header = supplyHeaderMapper.toHeader(supply);
        List<Supply> existingSupplies = findExistingSupplies(tenantContext, supply, header);
        for (Supply existingSupply : existingSupplies) {
            try {
                supplyService.delete(tenantContext, existingSupply.getUniqueId());
            } catch (Exception ex) {
                log.error("Not allowed to delete supply.", ex);
            }
        }
    }

    private List<Supply> findExistingSupplies(TenantContext tenantContext, Supply newSupply, SupplyHeader header) {
        return supplySearcher.suppliesByHeaderAndWeekRange(
                tenantContext, header, newSupply.getYearAndWeek(), newSupply.getYearAndWeek());
    }
}

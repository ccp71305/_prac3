package com.inttra.mercury.cam.supply.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyHeader;
import com.inttra.mercury.cam.supply.persistence.SupplySearcher;

import java.util.List;

@Singleton
public class SupplyHeaderSearchService {
    private final SupplySearcher supplySearcher;

    @Inject
    public SupplyHeaderSearchService(SupplySearcher supplySearcher) {
        this.supplySearcher = supplySearcher;
    }

    public List<Supply> findSupplies(TenantContext tenantContext,
                                     SupplyHeader supplyHeader,
                                     YearAndWeek from, YearAndWeek to) {
        return supplySearcher.suppliesByHeaderAndWeekRange(tenantContext, supplyHeader, from.toInt(), to.toInt());
    }
}

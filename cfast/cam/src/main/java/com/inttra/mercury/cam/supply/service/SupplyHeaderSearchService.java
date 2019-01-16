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
    private final SupplyOutboundEnricher supplyOutboundEnricher;

    @Inject
    public SupplyHeaderSearchService(SupplySearcher supplySearcher, SupplyOutboundEnricher supplyOutboundEnricher) {
        this.supplySearcher = supplySearcher;
        this.supplyOutboundEnricher = supplyOutboundEnricher;
    }

    public List<Supply> findSupplies(TenantContext tenantContext,
                                     SupplyHeader supplyHeader,
                                     YearAndWeek from, YearAndWeek to) {
        List<Supply> supplies = supplySearcher.suppliesByHeaderAndWeekRange(tenantContext, supplyHeader, from.toInt(), to.toInt());
        supplyOutboundEnricher.enrich(supplies);
        return supplies;
    }
}

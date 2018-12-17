package com.inttra.mercury.cam.supply.api;

import com.google.inject.ImplementedBy;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.service.SupplyService;

import java.util.List;
import java.util.Optional;

@ImplementedBy(SupplyService.class)
public interface SupplyFinder {
    Optional<Supply> findOne(TenantContext context, String supplyId);

    List<Supply> findRange(TenantContext context, YearAndWeek from, YearAndWeek to);
}

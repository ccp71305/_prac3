package com.inttra.mercury.cfast.dashboards.supply.domain.filters;

import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.ddbmodel.RateType;

import java.util.function.Predicate;

public class SupplyFilter implements Predicate<LightSupply> {
    private SupplyDetailFilter supplyDetailFilter;
    private int serviceId;

    public SupplyFilter(int carrierId, int serviceId, int yearWeek, String tradeLane, RateType rateType) {
        this(new SupplyDetailFilter(carrierId, yearWeek, tradeLane, rateType), serviceId);
    }

    public SupplyFilter(SupplyDetailFilter supplyDetailFilter, int serviceId) {
        setSupplyDetailFilter(supplyDetailFilter);
        setServiceId(serviceId);
    }

    private void setSupplyDetailFilter(SupplyDetailFilter supplyDetailFilter) {
        if (supplyDetailFilter == null) {
            throw new IllegalArgumentException("supplyDetailFilter");
        }
        this.supplyDetailFilter = supplyDetailFilter;
    }

    private void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    @Override
    public boolean test(LightSupply supply) {
        return supplyDetailFilter.test(supply)
                && supply.getServiceId() == serviceId;
    }
}

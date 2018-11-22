package com.inttra.mercury.cfast.dashboards.supply.domain.filters;

import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.ddbmodel.RateType;

import java.util.function.Predicate;

public final class SupplyDetailFilter implements Predicate<LightSupply> {
    private SupplySummaryFilter supplySummaryFilter;
    private int carrierId;

    public SupplyDetailFilter(int carrierId, int yearWeek, String tradeLane, RateType rateType) {
        this(new SupplySummaryFilter(yearWeek, tradeLane, rateType), carrierId);
    }

    public SupplyDetailFilter(SupplySummaryFilter supplySummaryFilter, int carrierId) {
        setSupplySummaryFilter(supplySummaryFilter);
        setCarrierId(carrierId);
    }

    private void setSupplySummaryFilter(SupplySummaryFilter supplySummaryFilter) {
        if (supplySummaryFilter == null) {
            throw new IllegalArgumentException("supplySummaryFilter");
        }
        this.supplySummaryFilter = supplySummaryFilter;
    }

    private void setCarrierId(int carrierId) {
        this.carrierId = carrierId;
    }

    public int getCarrierId() {
        return carrierId;
    }

    public int getYearWeek() {
        return supplySummaryFilter.getYearWeek();
    }

    public String getTradeLane() {
        return supplySummaryFilter.getTradeLane();
    }

    public RateType getRateType() {
        return supplySummaryFilter.getRateType();
    }

    @Override
    public boolean test(LightSupply supply) {
        return supplySummaryFilter.test(supply)
                && supply.getCarrierParticipantId() == carrierId;
    }
}

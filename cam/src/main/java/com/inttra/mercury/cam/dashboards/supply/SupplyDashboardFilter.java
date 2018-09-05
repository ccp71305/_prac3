package com.inttra.mercury.cam.dashboards.supply;

import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.Value;

import java.util.Objects;
import java.util.function.Predicate;

@Value
public class SupplyDashboardFilter implements Predicate<Supply> {
    private final String tradeLane;
    private final RateType rateType;
    private final int serviceId;

    SupplyDashboardFilter(String tradeLane, RateType rateType, int serviceId) {
        this.tradeLane = tradeLane;
        this.rateType = rateType;
        this.serviceId = serviceId;
    }

    @Override
    public boolean test(Supply supply) {
        return tradeLaneEquals(supply) &&
                supply.getRateType() == rateType &&
                Objects.equals(supply.getDetails().getServiceId(), serviceId);
    }

    private boolean tradeLaneEquals(Supply supply) {
        if (supply.getDetails() == null || supply.getDetails().getTradeLane() == null) {
            return false;
        }
        return supply.getDetails().getTradeLane().equals(tradeLane);
    }
}

package com.inttra.mercury.cfast.dashboards.supply.domain.filters;

import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.ddbmodel.RateType;
import lombok.Getter;
import org.apache.commons.lang.StringUtils;

import java.util.Objects;
import java.util.function.Predicate;

@Getter
public final class SupplySummaryFilter implements Predicate<LightSupply> {
    private int yearWeek;
    private String tradeLane;
    private RateType rateType;

    public SupplySummaryFilter(int yearWeek, String tradeLane, RateType rateType) {
        setYearWeek(yearWeek);
        setTradeLane(tradeLane);
        setRateType(rateType);
    }

    private void setYearWeek(int yearWeek) {
        this.yearWeek = yearWeek;
    }

    private void setTradeLane(String tradeLane) {
        if (StringUtils.isBlank(tradeLane)) {
            throw new IllegalArgumentException("tradeLane");
        }
        this.tradeLane = tradeLane;
    }

    private void setRateType(RateType rateType) {
        if (rateType == null) {
            throw new IllegalArgumentException("rateType");
        }
        this.rateType = rateType;
    }

    @Override
    public boolean test(LightSupply supply) {
        return supply.getYearAndWeek() == yearWeek
                && Objects.equals(supply.getTradeLane(), tradeLane)
                && supply.getRateType() == rateType;
    }
}

package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import com.inttra.mercury.cfast.ddbmodel.Versioned;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import lombok.Builder;
import lombok.Value;

@Builder
@Value
public final class LightForecast implements HasKey<String>, Versioned {
    private final String uniqueId;
    private final int globalParticipantId;
    private final int yearAndWeek;
    private final double teuQuantity;
    private final int allocatedQty;
    private final int allocationBookedQty;
    private final String customerKey;
    private final TradeLane tradeLane;
    private final int portOfLoad;
    private final int portOfDischarge;
    private final Integer version;

    @Override
    public String getKey() {
        return uniqueId;
    }
}

package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public final class ForecastAggregateKey {
    private final int globalParticipantId;
    private final String customerId;
    private final TradeLane tradeLane;
    private final int portOfLoadId;
    private final int portOfDischargeId;
    private final int yearAndWeek;
}

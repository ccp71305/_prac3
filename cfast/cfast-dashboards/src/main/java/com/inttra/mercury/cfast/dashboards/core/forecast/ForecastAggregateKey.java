package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public final class ForecastAggregateKey {
    private int globalParticipantId;
    private String customerId;
    private TradeLane tradeLane;
    private int portOfLoadId;
    private int portOfDischargeId;
    private int yearAndWeek;
}

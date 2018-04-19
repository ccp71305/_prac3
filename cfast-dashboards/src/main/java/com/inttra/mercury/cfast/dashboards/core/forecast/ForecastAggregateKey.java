package com.inttra.mercury.cfast.dashboards.core.forecast;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ForecastAggregateKey {

    private String customerId;
    private String tradeLane;
    private Integer portOfLoadId;
    private Integer portOfDischargeId;
    private Integer yearAndWeek;

}

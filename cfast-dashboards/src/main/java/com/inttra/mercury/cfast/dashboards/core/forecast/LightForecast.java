package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import com.inttra.mercury.cfast.ddbmodel.Versioned;
import lombok.Builder;
import lombok.Value;

@Builder
@Value
public class LightForecast implements HasKey<String>, Versioned {
    private final String uniqueId;
    private final int globalParticipantId;
    private final int yearAndWeek;
    private final double teuQuantity;
    private final double allocatedQty;
    private final double allocationBookedQty;
    private final String customerKey;
    private String tradeLane;
    private int portOfLoad;
    private int portOfDischarge;
    private final Integer version;

    @Override
    public String getKey() {
        return uniqueId;
    }
}

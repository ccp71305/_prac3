package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import com.inttra.mercury.cfast.ddbmodel.Versioned;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Value;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public final class LightForecast implements HasKey<String>, Versioned {
    private String uniqueId;
    private int globalParticipantId;
    private int yearAndWeek;
    private double teuQuantity;
    private int allocatedQty;
    private int allocationBookedQty;
    private String customerKey;
    private TradeLane tradeLane;
    private int portOfLoad;
    private int portOfDischarge;
    private Integer version;

    @Override
    public String getKey() {
        return uniqueId;
    }
}

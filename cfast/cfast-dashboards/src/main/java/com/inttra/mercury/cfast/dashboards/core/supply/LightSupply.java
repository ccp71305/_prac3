package com.inttra.mercury.cfast.dashboards.core.supply;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.cfast.dashboards.core.tenant.TenantSpecific;
import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import com.inttra.mercury.cfast.ddbmodel.RateType;
import com.inttra.mercury.cfast.ddbmodel.Versioned;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LightSupply implements HasKey<String>, Versioned, TenantSpecific {
    public static final int NO_PORT = 0;

    private String uniqueId;
    private int globalParticipantId;
    private int carrierParticipantId;
    private int serviceId;
    private String contractId;
    private String tradeLane;
    private int qty;
    private int allocatedQty;
    private int allocationBookedQty;
    private int supplyBookedQty;
    private Integer version;
    private int yearAndWeek;
    private RateType rateType;
    private int portOfLoad;

    @JsonIgnore
    @Override
    public String getKey() {
        return uniqueId;
    }
}

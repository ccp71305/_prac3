package com.inttra.mercury.cfast.dashboards.core.supply;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.cfast.dashboards.core.tenant.TenantSpecific;
import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import com.inttra.mercury.cfast.ddbmodel.RateType;
import com.inttra.mercury.cfast.ddbmodel.Versioned;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LightSupply implements HasKey<String>, Versioned, TenantSpecific {
    public static final int NO_PORT = 0;

    private final String uniqueId;
    private final int globalParticipantId;
    private final int carrierParticipantId;
    private final int serviceId;
    private final String contractId;
    private final String tradeLane;
    private final int qty;
    private final int allocatedQty;
    private final int allocationBookedQty;
    private final int supplyBookedQty;
    private final Integer version;
    private final int yearAndWeek;
    private final RateType rateType;
    private final int portOfLoad;

    @JsonIgnore
    @Override
    public String getKey() {
        return uniqueId;
    }
}

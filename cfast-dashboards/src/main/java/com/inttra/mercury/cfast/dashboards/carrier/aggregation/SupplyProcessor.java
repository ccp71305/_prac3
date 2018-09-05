package com.inttra.mercury.cfast.dashboards.carrier.aggregation;

import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.framework.Accumulator;
import com.inttra.mercury.cfast.dashboards.framework.Reducer;
import org.apache.commons.lang3.ObjectUtils;

import java.util.Optional;

public class SupplyProcessor implements Accumulator<LightSupply>, Reducer<LightSupply> {
    private static final int NULL_VALUE = 0;

    @Override
    public LightSupply accumulate(LightSupply s1, LightSupply s2) {
        return LightSupply.builder()
                .uniqueId(s1.getUniqueId())
                .serviceId(firstNotZero(s1.getServiceId(), s2.getServiceId()))
                .globalParticipantId(firstNotZero(s1.getGlobalParticipantId(), s2.getGlobalParticipantId()))
                .contractId(ObjectUtils.firstNonNull(s1.getContractId(), s2.getContractId()))
                .tradeLane(ObjectUtils.firstNonNull(s1.getTradeLane(), s2.getTradeLane()))
                .carrierParticipantId(firstNotZero(s1.getCarrierParticipantId(), s2.getCarrierParticipantId()))
                .qty(s1.getQty() + s2.getQty())
                .allocatedQty(s1.getAllocatedQty() + s2.getAllocatedQty())
                .allocationBookedQty(s1.getAllocationBookedQty() + s2.getAllocationBookedQty())
                .supplyBookedQty(s1.getSupplyBookedQty() + s2.getSupplyBookedQty())
                .yearAndWeek(firstNotZero(s1.getYearAndWeek(), s2.getYearAndWeek()))
                .rateType(ObjectUtils.firstNonNull(s1.getRateType(), s2.getRateType()))
                .portOfLoad(firstNotZero(s1.getPortOfLoad(), s2.getPortOfLoad()))
                .version(ObjectUtils.firstNonNull(s1.getVersion(), s2.getVersion()))
                .build();
    }

    @Override
    public Optional<LightSupply> reduce(LightSupply s1, LightSupply s2) {
        LightSupply lightSupply = LightSupply.builder()
                .uniqueId(s1.getUniqueId())
                .serviceId(firstNotZero(s1.getServiceId(), s2.getServiceId()))
                .globalParticipantId(firstNotZero(s1.getGlobalParticipantId(), s2.getGlobalParticipantId()))
                .contractId(ObjectUtils.firstNonNull(s1.getContractId(), s2.getContractId()))
                .tradeLane(ObjectUtils.firstNonNull(s1.getTradeLane(), s2.getTradeLane()))
                .carrierParticipantId(firstNotZero(s1.getCarrierParticipantId(), s2.getCarrierParticipantId()))
                .qty(Math.abs(s1.getQty() - s2.getQty()))
                .allocatedQty(Math.abs(s1.getAllocatedQty() - s2.getAllocatedQty()))
                .allocationBookedQty(Math.abs(s1.getAllocationBookedQty() - s2.getAllocationBookedQty()))
                .supplyBookedQty(Math.abs(s1.getSupplyBookedQty() - s2.getSupplyBookedQty()))
                .yearAndWeek(firstNotZero(s1.getYearAndWeek(), s2.getYearAndWeek()))
                .rateType(ObjectUtils.firstNonNull(s1.getRateType(), s2.getRateType()))
                .portOfLoad(firstNotZero(s1.getPortOfLoad(), s2.getPortOfLoad()))
                .version(ObjectUtils.firstNonNull(s1.getVersion(), s2.getVersion()))
                .build();
        return hasValue(lightSupply) ? Optional.of(lightSupply) : Optional.empty();
    }

    private boolean hasValue(LightSupply supply) {
        return supply.getQty() != NULL_VALUE ||
                supply.getAllocatedQty() != NULL_VALUE ||
                supply.getAllocationBookedQty() != NULL_VALUE ||
                supply.getSupplyBookedQty() != NULL_VALUE;
    }

    private int firstNotZero(int v1, int v2) {
        return v1 == NULL_VALUE ? v2 : v1;
    }
}

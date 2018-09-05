package com.inttra.mercury.cfast.dashboards.customer.aggregation;

import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecast;
import com.inttra.mercury.cfast.dashboards.framework.Accumulator;
import com.inttra.mercury.cfast.dashboards.framework.Reducer;
import org.apache.commons.lang3.ObjectUtils;

import java.util.Optional;

@Singleton
public class ForecastProcessor implements Accumulator<LightForecast>, Reducer<LightForecast> {
    private static final int NULL_VALUE = 0;

    @Override
    public LightForecast accumulate(LightForecast f1, LightForecast f2) {
        return LightForecast.builder()
                .uniqueId(f1.getUniqueId())
                .customerKey(ObjectUtils.firstNonNull(f1.getCustomerKey(), f2.getCustomerKey()))
                .tradeLane(ObjectUtils.firstNonNull(f1.getTradeLane(), f2.getTradeLane()))
                .version(ObjectUtils.firstNonNull(f1.getVersion(), f2.getVersion()))
                .yearAndWeek(firstNotZero(f1.getYearAndWeek(), f2.getYearAndWeek()))
                .globalParticipantId(firstNotZero(f1.getGlobalParticipantId(), f2.getGlobalParticipantId()))
                .portOfLoad(firstNotZero(f1.getPortOfLoad(), f2.getPortOfLoad()))
                .portOfDischarge(firstNotZero(f1.getPortOfDischarge(), f2.getPortOfDischarge()))
                .teuQuantity(f1.getTeuQuantity() + f2.getTeuQuantity())
                .allocatedQty(f1.getAllocatedQty() + f2.getAllocatedQty())
                .allocationBookedQty(f1.getAllocationBookedQty() + f2.getAllocationBookedQty())
                .build();
    }

    @Override
    public Optional<LightForecast> reduce(LightForecast f1, LightForecast f2) {
        LightForecast lightForecast = LightForecast.builder()
                .uniqueId(f1.getUniqueId())
                .customerKey(ObjectUtils.firstNonNull(f1.getCustomerKey(), f2.getCustomerKey()))
                .tradeLane(ObjectUtils.firstNonNull(f1.getTradeLane(), f2.getTradeLane()))
                .version(ObjectUtils.firstNonNull(f1.getVersion(), f2.getVersion()))
                .yearAndWeek(firstNotZero(f1.getYearAndWeek(), f2.getYearAndWeek()))
                .globalParticipantId(firstNotZero(f1.getGlobalParticipantId(), f2.getGlobalParticipantId()))
                .portOfLoad(firstNotZero(f1.getPortOfLoad(), f2.getPortOfLoad()))
                .portOfDischarge(firstNotZero(f1.getPortOfDischarge(), f2.getPortOfDischarge()))
                .teuQuantity(Math.abs(f1.getTeuQuantity() - f2.getTeuQuantity()))
                .allocatedQty(f1.getAllocatedQty() - f2.getAllocatedQty())
                .allocationBookedQty(f1.getAllocationBookedQty() - f2.getAllocationBookedQty())
                .build();
        if (isEmpty(lightForecast)) {
            return Optional.empty();
        }
        return Optional.of(lightForecast);
    }

    private boolean isEmpty(LightForecast lightForecast) {
        return lightForecast.getTeuQuantity() == 0
                && lightForecast.getAllocatedQty() == 0
                && lightForecast.getAllocationBookedQty() == 0;
    }

    private int firstNotZero(int v1, int v2) {
        return v1 == NULL_VALUE ? v2 : v1;
    }
}

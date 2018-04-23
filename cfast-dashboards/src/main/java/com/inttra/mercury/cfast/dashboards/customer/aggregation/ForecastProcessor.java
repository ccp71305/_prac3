package com.inttra.mercury.cfast.dashboards.customer.aggregation;

import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecast;
import com.inttra.mercury.cfast.dashboards.framework.Accumulator;
import com.inttra.mercury.cfast.dashboards.framework.Reducer;

import java.util.Optional;

@Singleton
public class ForecastProcessor implements Accumulator<LightForecast>, Reducer<LightForecast> {
    @Override
    public LightForecast accumulate(LightForecast f1, LightForecast f2) {
        return LightForecast.builder()
                .customerKey(f1.getCustomerKey())
                .globalParticipantId(f1.getGlobalParticipantId())
                .portOfLoad(f1.getPortOfLoad())
                .portOfDischarge(f1.getPortOfDischarge())
                .teuQuantity(f1.getTeuQuantity())
                .uniqueId(f1.getUniqueId())
                .tradeLane(f1.getTradeLane())
                .yearAndWeek(f1.getYearAndWeek())
                .version(f1.getVersion())
                .allocatedQty(f1.getAllocatedQty() + f2.getAllocatedQty())
                .allocationBookedQty(f1.getAllocationBookedQty() + f2.getAllocationBookedQty())
                .build();
    }

    @Override
    public Optional<LightForecast> reduce(LightForecast f1, LightForecast f2) {
        LightForecast lightForecast = LightForecast.builder()
                .customerKey(f1.getCustomerKey())
                .globalParticipantId(f1.getGlobalParticipantId())
                .portOfLoad(f1.getPortOfLoad())
                .portOfDischarge(f1.getPortOfDischarge())
                .teuQuantity(f1.getTeuQuantity())
                .tradeLane(f1.getTradeLane())
                .uniqueId(f1.getUniqueId())
                .yearAndWeek(f1.getYearAndWeek())
                .version(f1.getVersion())
                .allocatedQty(f1.getAllocatedQty() - f2.getAllocatedQty())
                .allocationBookedQty(f1.getAllocationBookedQty() - f2.getAllocationBookedQty())
                .build();
        return Optional.of(lightForecast);
    }
}

package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.config.Bindings;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Singleton
public class LightForecastService {
    private final Store<String, LightForecast> semiAggrForecastStore;

    @Inject
    public LightForecastService(@Bindings.SemiAggrForecastStore Store<String, LightForecast> semiAggrForecastStore) {
        this.semiAggrForecastStore = semiAggrForecastStore;
    }

    public List<LightForecast> getForecastsBy(int globalParticipantId, String customerKey, int yearAndWeek, TradeLane tradeLane, Set<Integer> portsOfLoad, Set<Integer> portsOfDischarge) {
        return semiAggrForecastStore.query(lightForecast ->
                globalParticipantId == lightForecast.getGlobalParticipantId()
                        && yearAndWeek == lightForecast.getYearAndWeek()
                        && (customerKey == null || Objects.equals(customerKey, lightForecast.getCustomerKey()))
                        && (portsOfLoad == null || portsOfLoad.isEmpty() || portsOfLoad.contains(lightForecast.getPortOfLoad()))
                        && (portsOfDischarge == null || portsOfDischarge.isEmpty() || portsOfDischarge.contains(lightForecast.getPortOfDischarge()))
                        && (tradeLane == null || lightForecast.getTradeLane().equals(tradeLane)));
    }

    public Optional<LightForecast> getForecastById(int globalParticipantId, String forecastId) {
        return semiAggrForecastStore.getItem(forecastId)
                .filter(lightForecast -> lightForecast.getGlobalParticipantId() == globalParticipantId);
    }
}

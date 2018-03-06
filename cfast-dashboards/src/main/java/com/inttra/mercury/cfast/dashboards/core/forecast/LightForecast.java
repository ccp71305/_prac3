package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import lombok.Builder;
import lombok.Value;

@Builder
@Value
public class LightForecast implements HasKey<String> {
    private final String uniqueId;
    private final int globalParticipantId;
    private final int yearAndWeek;
    private final float teuQuantity;
    private final String customerKey;
    private int portOfLoad;
    private final Integer version;

    @Override
    public String getKey() {
        return uniqueId;
    }
}

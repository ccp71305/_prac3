package com.inttra.mercury.oceanschedules.collector.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

public class OceanSchedulesCollectorConfig extends ApplicationConfiguration {

    @Getter
    @Setter
    private List<ExternalServiceDefinition> externalServiceDefinitions;

    @Getter
    @Setter
    ScheduleCollectorConfig scheduleCollectorConfig;

}

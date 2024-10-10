package com.inttra.mercury.oceanschedules.collector.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.DatabaseAppConfig;
import io.dropwizard.db.DataSourceFactory;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class OceanSchedulesCollectorConfig extends ApplicationConfiguration implements DatabaseAppConfig {

    @Getter
    @Setter
    private ExternalServiceDefinition externalServiceDefinition;

    @Getter
    @Setter
    ScheduleCollectorConfig scheduleCollectorConfig;

    @Valid
    @NotNull
    private DataSourceFactory database;

    @Valid
    @NotNull
    @Getter
    @Setter
    private S3Config s3Config;

    @Valid
    @NotNull
    @Getter
    @Setter
    private DataSourceFactory readOnlyDatabase;

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }

    @Getter
    @Setter
    private List<String> retryErrorCodes;

}

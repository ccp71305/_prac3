package com.inttra.mercury.bkfeed.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.common.listener.MQConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import io.dropwizard.db.DataSourceFactory;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class BookingPIApplicationConfig extends ApplicationConfiguration {
    @JsonProperty
    @NotNull
    private MQConfig mqPickupConfig;

    @Valid
    @NotNull
    @JsonProperty
    private DataSourceFactory database = new DataSourceFactory();

    @JsonProperty
    @NotNull
    private boolean usePassThrough;

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }
}


package com.inttra.mercury.shipment.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.DatabaseAppConfig;
import io.dropwizard.db.DataSourceFactory;
import java.util.Map;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

public class ShipmentConfig extends ApplicationConfiguration implements DatabaseAppConfig {

    @Valid
    @NotNull
    private DataSourceFactory database;

    @Valid
    private Map<String, String> surroundingPortMapping;

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }
}

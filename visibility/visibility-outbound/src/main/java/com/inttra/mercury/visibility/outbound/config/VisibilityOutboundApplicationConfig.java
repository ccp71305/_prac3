package com.inttra.mercury.visibility.outbound.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.DatabaseAppConfig;
import com.inttra.mercury.visibility.common.config.VisibilityApplicationConfig;
import io.dropwizard.db.DataSourceFactory;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public class VisibilityOutboundApplicationConfig extends VisibilityApplicationConfig implements DatabaseAppConfig {

    @Valid
    @NotNull
    private DataSourceFactory database;
    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }

    @Valid
    @NotNull
    @Getter
    @Setter
    private DataSourceFactory readOnlyDatabase;

    @Getter
    @Setter
    private OutboundProcessorConfig outboundProcessorConfig;

}

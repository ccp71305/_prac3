package com.inttra.mercury.sepoller.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.common.config.SQSConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import io.dropwizard.db.DataSourceFactory;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Map;

@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class SEPollerApplicationConfig extends ApplicationConfiguration {
    @Valid
    @NotNull
    @JsonProperty
    private DataSourceFactory database = new DataSourceFactory();

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }

    @JsonProperty
    @NotNull
    private Map<Integer, Map<String, String>> listeners;

    @JsonProperty
    @NotNull
    @Valid
    private SQSConfig sqsDestinationConfig;

    @JsonProperty
    @NotNull
    private boolean enableSEProcessing;


}


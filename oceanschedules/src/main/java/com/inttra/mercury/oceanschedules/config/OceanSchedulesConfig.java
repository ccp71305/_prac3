package com.inttra.mercury.oceanschedules.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.DatabaseAppConfig;
import io.dropwizard.db.DataSourceFactory;

import java.util.Map;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

public class OceanSchedulesConfig extends ApplicationConfiguration implements DatabaseAppConfig {

    @Valid
    @NotNull
    private DataSourceFactory database = new DataSourceFactory();
    
    @Valid
    @NotNull
    private ApiBehavior apiBehavior;
    
    @Valid
    private ServiceDiscovery serviceDiscovery;
    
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

    @JsonProperty("apiBehavior")
    public ApiBehavior getApiBehavior() {
        return apiBehavior;
    }

    public void setApiBehavior(ApiBehavior apiBehavior) {
        this.apiBehavior = apiBehavior;
        if(apiBehavior.getMaxScheduleQueryResultSize() == 0) {
            apiBehavior.setMaxScheduleQueryResultSize(500);
        }
    }

    @JsonProperty("serviceDiscovery")
    public ServiceDiscovery getServiceDiscovery() {
        return serviceDiscovery;
    }

    public void setServiceDiscovery(ServiceDiscovery serviceDiscovery) {
        this.serviceDiscovery = serviceDiscovery;
    }

    @JsonProperty("surroundingPortMapping")
    public Map<String, String> getSurroundingPortMapping() {
        return surroundingPortMapping;
    }

    public void setSurroundingPortMapping(Map<String, String> surroundingPortMapping) {
        this.surroundingPortMapping = surroundingPortMapping;
    }
}

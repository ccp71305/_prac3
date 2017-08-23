package com.inttra.mercury.oceanschedules.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.DatabaseAppConfig;
import com.inttra.mercury.config.ParameterStore;
import io.dropwizard.db.DataSourceFactory;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Map;

public class OceanSchedulesConfig extends ApplicationConfiguration implements DatabaseAppConfig {
    @Valid
    @NotNull
    private DataSourceFactory database;
    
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
        setUpCredentials(factory);
        this.database = factory;
    }

    /**
     * Assuming sensitive data is stored in AWS Parameter Store
     * and client id/password are parameter names.
     *
     * Sensitive data is delivered and decrypted at the moment of application start.
     * Parameter names are replaced with their values single time during Dropwizard configs set-up.
     */
    private void setUpCredentials(DataSourceFactory factory) {
        final ParameterStore parameterStore = new ParameterStore();
        parameterStore.process(factory.getUser(), factory::setUser);
        parameterStore.process(factory.getPassword(), factory::setPassword);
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

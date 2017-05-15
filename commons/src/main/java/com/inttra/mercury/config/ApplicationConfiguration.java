package com.inttra.mercury.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.dropwizard.Configuration;
import io.dropwizard.client.JerseyClientConfiguration;
import io.dropwizard.db.DataSourceFactory;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * ApplicationConfiguration for dropwizard yml
 */
public class ApplicationConfiguration extends Configuration {

    @Valid
    @NotNull
    private DataSourceFactory database = new DataSourceFactory();

    @JsonProperty("database")
    public void setDataSourceFactory(DataSourceFactory factory) {
        this.database = factory;
    }

    @JsonProperty("database")
    public DataSourceFactory getDataSourceFactory() {
        return database;
    }

    @Valid
    private JerseyClientConfiguration jerseyClient = new JerseyClientConfiguration();

    @Valid
    private ServiceDiscovery serviceDiscovery;

    @Valid
    @NotNull
    @JsonProperty("webserviceResourceURI")
    private WebserviceResourceURI webserviceResourceURI;

    @JsonProperty("jerseyClient")
    public JerseyClientConfiguration getJerseyClientConfiguration() {
        return jerseyClient;
    }

    public void setJerseyClient(JerseyClientConfiguration jerseyClient) {
        this.jerseyClient = jerseyClient;
    }

    @JsonProperty("serviceDiscovery")
    public ServiceDiscovery getServiceDiscovery() {
        return serviceDiscovery;
    }

    public void setServiceDiscovery(ServiceDiscovery serviceDiscovery) {
        this.serviceDiscovery = serviceDiscovery;
    }

    @JsonProperty("webserviceResourceURI")
    public WebserviceResourceURI getWebserviceResourceURI() {
        return webserviceResourceURI;
    }

    public void setWebserviceResourceURI(WebserviceResourceURI webserviceResourceURI) {
        this.webserviceResourceURI = webserviceResourceURI;
    }
}

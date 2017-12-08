package com.inttra.mercury.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.dropwizard.Configuration;
import io.dropwizard.client.JerseyClientConfiguration;
import io.dropwizard.db.DataSourceFactory;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * ApplicationConfiguration for dropwizard yml
 */
public class ApplicationConfiguration extends Configuration {

    @Valid
    private JerseyClientConfiguration jerseyClient = new JerseyClientConfiguration();

    @Valid
    @NotNull
    @JsonProperty("securityResources")
    private SecurityResources securityResources;

    private PartnerDetails partnerDetails;

    @Valid
    @JsonProperty
    private List<ServiceDefinition> serviceDefinitions;

    @JsonProperty("jerseyClient")
    public JerseyClientConfiguration getJerseyClientConfiguration() {
        return jerseyClient;
    }

    public void setJerseyClient(JerseyClientConfiguration jerseyClient) {
        this.jerseyClient = jerseyClient;
    }

    @JsonProperty("securityResources")
    public SecurityResources getSecurityResources() {
        return securityResources;
    }

    public void setSecurityResources(SecurityResources securityResources) {
        this.securityResources = securityResources;
    }

    public PartnerDetails getPartnerDetails() {
        return partnerDetails;
    }

    public void setPartnerDetails(PartnerDetails partnerDetails) {
        this.partnerDetails = partnerDetails;
    }

    public List<ServiceDefinition> getServiceDefinitions() {
        return serviceDefinitions;
    }

    public void setServiceDefinitions(final List<ServiceDefinition> serviceDefinitions) {
        this.serviceDefinitions = serviceDefinitions;
    }

    //TODO: This needs to go when Auth is separated

    @JsonProperty("oktaConfig")
    private OktaConfig oktaConfig;

    private MailConfig mailConfig;

    public OktaConfig getOktaConfig() {
        return oktaConfig;
    }

    public void setOktaConfig(OktaConfig oktaConfig) {
        this.oktaConfig = oktaConfig;
    }

    public MailConfig getMailConfig() {
        return mailConfig;
    }

    public void setMailConfig(MailConfig mailConfig) {
        this.mailConfig = mailConfig;
    }

}

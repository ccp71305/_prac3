package com.inttra.mercury.oceanschedules.config;

import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Object for holding the serviceDiscovery yml config elements Service discovery
 * objects are used to hold restful api information
 */
public class ServiceDiscovery {
    @Valid
    @NotNull
    @NotEmpty
    private List<ServiceDiscoveryConfig> inttraResources;

    @Valid
    @NotNull
    @NotEmpty
    private List<ServiceDiscoveryConfig> carrierResources;

    @Valid
    @NotNull
    @NotEmpty
    private List<ServiceDiscoveryConfig> elasticCarrierResources;

    public List<ServiceDiscoveryConfig> getInttraResources() {
        return inttraResources;
    }

    public void setInttraResources(List<ServiceDiscoveryConfig> inttraResources) {
        this.inttraResources = inttraResources;
    }

    public List<ServiceDiscoveryConfig> getCarrierResources() {
        return carrierResources;
    }

    public void setCarrierResources(List<ServiceDiscoveryConfig> carrierResources) {
        this.carrierResources = carrierResources;
    }

    public List<ServiceDiscoveryConfig> getElasticCarrierResources() {
        return elasticCarrierResources;
    }

    public void setElasticCarrierResources(List<ServiceDiscoveryConfig> elasticCarrierResources) {
        this.elasticCarrierResources = elasticCarrierResources;
    }
}

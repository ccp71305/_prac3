package com.inttra.mercury.config;

import com.inttra.mercury.model.ServiceDiscoveryConfig;
import org.hibernate.validator.constraints.NotEmpty;

import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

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
}

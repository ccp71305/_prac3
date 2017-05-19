package com.inttra.mercury.oceanschedules.config;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;

import javax.validation.Valid;

public class OceanSchedulesConfig extends ApplicationConfiguration {
        @Valid
        private ServiceDiscovery serviceDiscovery;

        @JsonProperty("serviceDiscovery")
        public ServiceDiscovery getServiceDiscovery() {
            return serviceDiscovery;
        }

        public void setServiceDiscovery(ServiceDiscovery serviceDiscovery) {
            this.serviceDiscovery = serviceDiscovery;
        }
}

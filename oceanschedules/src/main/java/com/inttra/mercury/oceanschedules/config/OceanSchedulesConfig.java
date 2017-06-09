package com.inttra.mercury.oceanschedules.config;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ApplicationConfiguration;
import java.util.Map;

import javax.validation.Valid;

public class OceanSchedulesConfig extends ApplicationConfiguration {
        @Valid
        private ServiceDiscovery serviceDiscovery;

        @Valid
        private Map<String, String> surroundingPortMapping;
        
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

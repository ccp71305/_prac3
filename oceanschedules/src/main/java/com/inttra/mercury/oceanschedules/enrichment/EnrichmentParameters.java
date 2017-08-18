package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import lombok.Data;

import java.util.Map;

@Data
public class EnrichmentParameters {
    private Map<String, Object> requestQueryParams;
    private ServiceDiscoveryConfig serviceDiscoveryConfig;
}

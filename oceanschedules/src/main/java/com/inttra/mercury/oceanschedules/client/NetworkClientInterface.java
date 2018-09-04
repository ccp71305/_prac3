package com.inttra.mercury.oceanschedules.client;

import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;

public interface NetworkClientInterface {
    default String getUrlFromServiceDiscoveryConfig(ServiceDiscoveryConfig serviceDiscoveryConfig) {
        String url = null;
        if (serviceDiscoveryConfig != null) {
            if (!Strings.isNullOrEmpty(serviceDiscoveryConfig.getProtocol()) &&
                    !Strings.isNullOrEmpty(serviceDiscoveryConfig.getDomain()) &&
                    !Strings.isNullOrEmpty(serviceDiscoveryConfig.getBaseUri())) {
                url = serviceDiscoveryConfig.getProtocol() + "://" + serviceDiscoveryConfig.getDomain();
                if (!Strings.isNullOrEmpty(serviceDiscoveryConfig.getPort())) {
                    url = url + ":" + serviceDiscoveryConfig.getPort();
                }
                url = url + serviceDiscoveryConfig.getBaseUri();
                if (!Strings.isNullOrEmpty(serviceDiscoveryConfig.getPath())) {
                    url = url + serviceDiscoveryConfig.getPath();
                }
            }
        }
        return url;
    }
}

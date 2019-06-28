package com.inttra.mercury.oceanschedules.client.networkservices.auth;

import com.google.common.base.Strings;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Utility class to resolve Auth values from AWS Parameter Store
 */
@Slf4j
public class AuthUtil {
    public static void setClientIdAndClientSecret(List<ServiceDefinition> serviceDefinitions,
                                                  String authServiceName) {
        if (serviceDefinitions == null || serviceDefinitions.isEmpty()) {
            throw new IllegalArgumentException("Service Definition List cannot be null or empty");
        }
        if (Strings.isNullOrEmpty(authServiceName)) {
            throw new IllegalArgumentException("Auth Service Name must be provided");
        }
        Optional<ServiceDefinition> optionalAuthService = serviceDefinitions.stream()
                .filter(serviceDefinition -> authServiceName.equalsIgnoreCase(serviceDefinition.getName()))
                .findFirst();
        if (!optionalAuthService.isPresent()) {
            throw new NoSuchElementException(String.format("Could not find auth service %s in list of services", authServiceName));
        }
        ServiceDefinition authService = optionalAuthService.get();
        ParameterStoreLookup parameterStoreLookup = new ParameterStoreLookup();
        String authClientId = parameterStoreLookup.lookup(authService.getClientId());
        String authClientSecret = parameterStoreLookup.lookup(authService.getClientSecret());
        authService.setClientId(authClientId);
        authService.setClientSecret(authClientSecret);
    }

}


package com.inttra.mercury.booking.bridge.networkservices;

import com.inttra.mercury.booking.bridge.networkservices.auth.AuthUtil;
import com.inttra.mercury.config.ServiceDefinition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class AuthUtilTest {
    ServiceDefinition authServiceDefinition;
    List<ServiceDefinition> serviceDefinitions;
    String authServiceName = "auth";

    @BeforeEach
    public void setUp() throws Exception {
        authServiceDefinition = new ServiceDefinition();
        authServiceDefinition.setClientId("id");
        authServiceDefinition.setClientSecret("secret");
        authServiceDefinition.setName(authServiceName);
        authServiceDefinition.setUri("http://inttra.com/auth");
        serviceDefinitions = Arrays.asList(authServiceDefinition);
    }

       @Test
    public void nullServiceDefinition() {
        assertThrows(IllegalArgumentException.class, () -> {
            AuthUtil.setClientIdAndClientSecret(null, authServiceName);
        });
    }

    @Test
    public void emptyServiceDefinition() {
        
        assertThrows(IllegalArgumentException.class, () -> {
            AuthUtil.setClientIdAndClientSecret(new ArrayList<>(), authServiceName);
        });
    }

    @Test
    public void emptyServiceName() {
        
        assertThrows(IllegalArgumentException.class, () -> {
            AuthUtil.setClientIdAndClientSecret(List.of(new ServiceDefinition()), "");
        });
    }

    @Test
    public void nullServiceName() {
       
        assertThrows(IllegalArgumentException.class, () -> {
            AuthUtil.setClientIdAndClientSecret(List.of(new ServiceDefinition()), null);
        });
    }

    @Test
    public void invalidService() {
        
        assertThrows(Exception.class, () -> {
            ServiceDefinition serviceDefinition = new ServiceDefinition();
            serviceDefinition.setName("notAuth");
            AuthUtil.setClientIdAndClientSecret(List.of(serviceDefinition), "auth");
        });
    }
}
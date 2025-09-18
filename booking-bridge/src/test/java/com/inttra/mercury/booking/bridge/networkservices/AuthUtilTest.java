package com.inttra.mercury.booking.bridge.networkservices;

import com.inttra.mercury.booking.bridge.networkservices.auth.AuthUtil;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.config.ServiceDefinition;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthUtilTest {
    ServiceDefinition authServiceDefinition;
    List<ServiceDefinition> serviceDefinitions;
    String authServiceName = "auth";

    @Mock
    ParameterStoreLookup parameterStoreLookup;

    @BeforeEach
    public void setUp() throws Exception {
        authServiceDefinition = new ServiceDefinition();
        authServiceDefinition.setClientId("id");
        authServiceDefinition.setClientSecret("secret");
        authServiceDefinition.setName(authServiceName);
        authServiceDefinition.setUri("http://inttra.com/auth");
        serviceDefinitions = Arrays.asList(authServiceDefinition);
    }

   /* @Test
    public void setClientIdAndClientSecret() throws Exception {
        String client = "client";
        String secret = "shhh";
       when(parameterStoreLookup.lookup(authServiceDefinition.getClientId())).thenReturn(client);
       when(parameterStoreLookup.lookup(authServiceDefinition.getClientSecret())).thenReturn(secret);
      
        AuthUtil.setClientIdAndClientSecret(serviceDefinitions, authServiceName);
        Assertions.assertEquals(client,authServiceDefinition.getClientId());
        Assertions.assertEquals(secret, authServiceDefinition.getClientSecret());
    }*/

    @Test
    public void nullServiceDefinition() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> {
            AuthUtil.setClientIdAndClientSecret(null, authServiceName);
        });
    }

    @Test
    public void emptyServiceDefinition() throws Exception {
        
        assertThrows(IllegalArgumentException.class, () -> {
            AuthUtil.setClientIdAndClientSecret(new ArrayList<>(), authServiceName);
        });
    }

    @Test
    public void emptyServiceName() throws Exception {
        
        assertThrows(IllegalArgumentException.class, () -> {
            AuthUtil.setClientIdAndClientSecret(new ArrayList<>(), "");
        });
    }

    @Test
    public void nullServiceName() throws Exception {
       
        assertThrows(IllegalArgumentException.class, () -> {
            AuthUtil.setClientIdAndClientSecret(new ArrayList<>(), null);
        });
    }

    @Test
    public void invalidServiceName() throws Exception {
        
        assertThrows(IllegalArgumentException.class, () -> {
            AuthUtil.setClientIdAndClientSecret(new ArrayList<>(), "bad");
        });
    }
}
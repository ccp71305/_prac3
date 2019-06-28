package com.inttra.mercury.oceanschedules.client.networkservices.auth;

import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.config.ServiceDefinition;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

@RunWith(JMockit.class)
public class AuthUtilTest {
    ServiceDefinition authServiceDefinition;
    List<ServiceDefinition> serviceDefinitions;
    String authServiceName = "auth";

    @Mocked
    ParameterStoreLookup parameterStoreLookup;

    @Before
    public void setUp() throws Exception {
        authServiceDefinition = new ServiceDefinition();
        authServiceDefinition.setClientId("id");
        authServiceDefinition.setClientSecret("secret");
        authServiceDefinition.setName(authServiceName);
        authServiceDefinition.setUri("http://inttra.com/auth");
        serviceDefinitions = Arrays.asList(authServiceDefinition);
    }

    @Test
    public void setClientIdAndClientSecret() throws Exception {
        String client = "client";
        String secret = "shhh";
        new Expectations() {{
            parameterStoreLookup.lookup(authServiceDefinition.getClientId()); result = client;
            parameterStoreLookup.lookup(authServiceDefinition.getClientSecret()); result = secret;
        }};
        AuthUtil.setClientIdAndClientSecret(serviceDefinitions, authServiceName);
        assertEquals(client, authServiceDefinition.getClientId());
        assertEquals(secret, authServiceDefinition.getClientSecret());
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullServiceDefinition() throws Exception {
        AuthUtil.setClientIdAndClientSecret(null, authServiceName);
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyServiceDefinition() throws Exception {
        AuthUtil.setClientIdAndClientSecret(new ArrayList<>(), authServiceName);
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyServiceName() throws Exception {
        AuthUtil.setClientIdAndClientSecret(new ArrayList<>(), "");
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullServiceName() throws Exception {
        AuthUtil.setClientIdAndClientSecret(new ArrayList<>(), null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidServiceName() throws Exception {
        AuthUtil.setClientIdAndClientSecret(new ArrayList<>(), "bad");
    }

    @Test(expected = Exception.class)
    public void failedLookup() throws Exception {
        String client = "client";
        String secret = "shhh";
        new Expectations() {{
            parameterStoreLookup.lookup(anyString); result = new Exception("Mocked error");
        }};
        AuthUtil.setClientIdAndClientSecret(serviceDefinitions, authServiceName);
    }
}
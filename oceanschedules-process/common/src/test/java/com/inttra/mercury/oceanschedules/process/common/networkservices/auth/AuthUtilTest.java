package com.inttra.mercury.oceanschedules.process.common.networkservices.auth;

import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.config.ServiceDefinition;
import mockit.Expectations;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class AuthUtilTest {
    private static final String OTHER_SERVICE_NAME = "other";
    private static final String AUTH_SERVICE_NAME = "auth";
    private static final String CLIENT_ID = "clientId";
    private static final String CLIENT_SECRET = "clientSecret";
    private static final String NEW_CLIENT_ID = "newId";
    private static final String NEW_CLIENT_SECRET = "newSecret";
    private static final String UNKNOWN = "unknown";

    @Mocked
    private ParameterStoreLookup parameterStoreLookup;

    /**
     * Test valid setting of auth clientId and clientSecret
     */
    @Test
    public void validSetClientIdAndClientSecret() {
        new Expectations() {{
            parameterStoreLookup.lookup(CLIENT_ID);
            result = NEW_CLIENT_ID;
            parameterStoreLookup.lookup(CLIENT_SECRET);
            result = NEW_CLIENT_SECRET;
        }};
        ServiceDefinition authService = new ServiceDefinition();
        authService.setName(AUTH_SERVICE_NAME);
        authService.setClientId(CLIENT_ID);
        authService.setClientSecret(CLIENT_SECRET);
        ServiceDefinition otherService = new ServiceDefinition();
        otherService.setName(OTHER_SERVICE_NAME);
        List<ServiceDefinition> serviceDefinitions = Arrays.asList(authService, otherService);
        assertTrue(AuthUtil.setClientIdAndClientSecret(serviceDefinitions, AUTH_SERVICE_NAME));
        assertEquals(NEW_CLIENT_ID, authService.getClientId());
    }

    /**
     * Test missing auth service
     */
    @Test
    public void missingAuthSetClientIdAndClientSecret() {
        ServiceDefinition otherService = new ServiceDefinition();
        otherService.setName(OTHER_SERVICE_NAME);
        List<ServiceDefinition> serviceDefinitions = Arrays.asList(otherService);
        assertFalse(AuthUtil.setClientIdAndClientSecret(serviceDefinitions, AUTH_SERVICE_NAME));
    }

    /**
     * Test missing service list
     */
    @Test(expected = IllegalArgumentException.class)
    public void missingServiceListSetClientIdAndClientSecret() {
        List<ServiceDefinition> serviceDefinitions = null;
        AuthUtil.setClientIdAndClientSecret(serviceDefinitions, AUTH_SERVICE_NAME);
    }

    /**
     * Test missing service name
     */
    @Test(expected = IllegalArgumentException.class)
    public void missingServiceNameSetClientIdAndClientSecret() {
        ServiceDefinition authService = new ServiceDefinition();
        authService.setName(AUTH_SERVICE_NAME);
        authService.setClientId(CLIENT_ID);
        authService.setClientSecret(CLIENT_SECRET);
        ServiceDefinition otherService = new ServiceDefinition();
        otherService.setName(OTHER_SERVICE_NAME);
        List<ServiceDefinition> serviceDefinitions = Arrays.asList(authService, otherService);
        AuthUtil.setClientIdAndClientSecret(serviceDefinitions, null);
    }
}
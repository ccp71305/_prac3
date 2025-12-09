package com.inttra.mercury.oceanschedules.process.common.networkservices.auth;

import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.config.ServiceDefinition;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockedConstruction;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AuthUtilTest {
    private static final String OTHER_SERVICE_NAME = "other";
    private static final String AUTH_SERVICE_NAME = "auth";
    private static final String CUSTOM_SERVICE_NAME = "custom-auth";
    private static final String CLIENT_ID = "clientId";
    private static final String CLIENT_SECRET = "clientSecret";
    private static final String CLIENT_ID_PLACEHOLDER = "${ssm:client-id}";
    private static final String CLIENT_SECRET_PLACEHOLDER = "${ssm:client-secret}";
    private static final String RESOLVED_CLIENT_ID = "resolved-client-id-123";
    private static final String RESOLVED_CLIENT_SECRET = "resolved-secret-456";

    private List<ServiceDefinition> serviceDefinitions;
    private ServiceDefinition authService;
    private ServiceDefinition otherService;

    @Before
    public void setUp() {
        authService = new ServiceDefinition();
        authService.setName(AUTH_SERVICE_NAME);
        authService.setUri("https://auth.example.com");
        authService.setClientId(CLIENT_ID_PLACEHOLDER);
        authService.setClientSecret(CLIENT_SECRET_PLACEHOLDER);

        otherService = new ServiceDefinition();
        otherService.setName(OTHER_SERVICE_NAME);
        otherService.setUri("https://other.example.com");

        serviceDefinitions = new ArrayList<>();
        serviceDefinitions.add(authService);
        serviceDefinitions.add(otherService);
    }

    // ===== Success Tests =====

    /**
     * Test valid setting of auth clientId and clientSecret
     */
    @Test
    public void testSetClientIdAndClientSecret_Success() throws Exception {
        // Arrange
        try (MockedConstruction<ParameterStoreLookup> mockConstruction = mockConstruction(
                ParameterStoreLookup.class,
                (mock, context) -> {
                    when(mock.lookup(CLIENT_ID_PLACEHOLDER)).thenReturn(RESOLVED_CLIENT_ID);
                    when(mock.lookup(CLIENT_SECRET_PLACEHOLDER)).thenReturn(RESOLVED_CLIENT_SECRET);
                })) {

            // Act
            AuthUtil.setClientIdAndClientSecret(serviceDefinitions, AUTH_SERVICE_NAME);

            // Assert
            assertEquals(RESOLVED_CLIENT_ID, authService.getClientId());
            assertEquals(RESOLVED_CLIENT_SECRET, authService.getClientSecret());
        }
    }

    @Test
    public void testSetClientIdAndClientSecret_UpdatesCorrectService() throws Exception {
        // Arrange
        try (MockedConstruction<ParameterStoreLookup> mockConstruction = mockConstruction(
                ParameterStoreLookup.class,
                (mock, context) -> {
                    when(mock.lookup(anyString())).thenReturn("resolved-value");
                })) {

            // Act
            AuthUtil.setClientIdAndClientSecret(serviceDefinitions, AUTH_SERVICE_NAME);

            // Assert
            assertNotNull(authService.getClientId());
            assertNotNull(authService.getClientSecret());
            // Other service should not be affected
            assertNull(otherService.getClientId());
            assertNull(otherService.getClientSecret());
        }
    }

    @Test
    public void testSetClientIdAndClientSecret_WithCustomAuthServiceName() throws Exception {
        // Arrange
        ServiceDefinition customAuthService = new ServiceDefinition();
        customAuthService.setName(CUSTOM_SERVICE_NAME);
        customAuthService.setUri("https://custom-auth.example.com");
        customAuthService.setClientId(CLIENT_ID_PLACEHOLDER);
        customAuthService.setClientSecret(CLIENT_SECRET_PLACEHOLDER);
        
        serviceDefinitions.add(customAuthService);

        try (MockedConstruction<ParameterStoreLookup> mockConstruction = mockConstruction(
                ParameterStoreLookup.class,
                (mock, context) -> {
                    when(mock.lookup(CLIENT_ID_PLACEHOLDER)).thenReturn(RESOLVED_CLIENT_ID);
                    when(mock.lookup(CLIENT_SECRET_PLACEHOLDER)).thenReturn(RESOLVED_CLIENT_SECRET);
                })) {

            // Act
            AuthUtil.setClientIdAndClientSecret(serviceDefinitions, CUSTOM_SERVICE_NAME);

            // Assert
            assertEquals(RESOLVED_CLIENT_ID, customAuthService.getClientId());
            assertEquals(RESOLVED_CLIENT_SECRET, customAuthService.getClientSecret());
            // Original auth service should not be updated
            assertEquals(CLIENT_ID_PLACEHOLDER, authService.getClientId());
        }
    }

    @Test
    public void testSetClientIdAndClientSecret_CaseInsensitiveServiceName() throws Exception {
        // Arrange
        try (MockedConstruction<ParameterStoreLookup> mockConstruction = mockConstruction(
                ParameterStoreLookup.class,
                (mock, context) -> {
                    when(mock.lookup(anyString())).thenReturn("resolved-value");
                })) {

            // Act - Using uppercase while service is lowercase
            AuthUtil.setClientIdAndClientSecret(serviceDefinitions, "AUTH");

            // Assert
            assertNotNull(authService.getClientId());
            assertNotNull(authService.getClientSecret());
        }
    }

    @Test
    public void testSetClientIdAndClientSecret_WithMixedCaseServiceName() throws Exception {
        // Arrange
        try (MockedConstruction<ParameterStoreLookup> mockConstruction = mockConstruction(
                ParameterStoreLookup.class,
                (mock, context) -> {
                    when(mock.lookup(anyString())).thenReturn("resolved-value");
                })) {

            // Act - Using mixed case
            AuthUtil.setClientIdAndClientSecret(serviceDefinitions, "AuTh");

            // Assert
            assertNotNull(authService.getClientId());
            assertNotNull(authService.getClientSecret());
        }
    }

    @Test
    public void testSetClientIdAndClientSecret_WithSingleServiceInList() throws Exception {
        // Arrange
        List<ServiceDefinition> singleServiceList = Collections.singletonList(authService);

        try (MockedConstruction<ParameterStoreLookup> mockConstruction = mockConstruction(
                ParameterStoreLookup.class,
                (mock, context) -> {
                    when(mock.lookup(CLIENT_ID_PLACEHOLDER)).thenReturn(RESOLVED_CLIENT_ID);
                    when(mock.lookup(CLIENT_SECRET_PLACEHOLDER)).thenReturn(RESOLVED_CLIENT_SECRET);
                })) {

            // Act
            AuthUtil.setClientIdAndClientSecret(singleServiceList, AUTH_SERVICE_NAME);

            // Assert
            assertEquals(RESOLVED_CLIENT_ID, authService.getClientId());
            assertEquals(RESOLVED_CLIENT_SECRET, authService.getClientSecret());
        }
    }

    @Test
    public void testSetClientIdAndClientSecret_WithMultipleServicesInList() throws Exception {
        // Arrange
        ServiceDefinition service1 = createServiceDefinition("service1");
        ServiceDefinition service2 = createServiceDefinition("service2");
        ServiceDefinition service3 = createServiceDefinition(AUTH_SERVICE_NAME);
        ServiceDefinition service4 = createServiceDefinition("service4");
        
        List<ServiceDefinition> multipleServices = Arrays.asList(service1, service2, service3, service4);

        try (MockedConstruction<ParameterStoreLookup> mockConstruction = mockConstruction(
                ParameterStoreLookup.class,
                (mock, context) -> {
                    when(mock.lookup(anyString())).thenReturn("resolved-value");
                })) {

            // Act
            AuthUtil.setClientIdAndClientSecret(multipleServices, AUTH_SERVICE_NAME);

            // Assert
            assertEquals("resolved-value", service3.getClientId());
            assertEquals("resolved-value", service3.getClientSecret());
            // Others should not be affected
            assertEquals(CLIENT_ID_PLACEHOLDER, service1.getClientId());
            assertEquals(CLIENT_ID_PLACEHOLDER, service2.getClientId());
            assertEquals(CLIENT_ID_PLACEHOLDER, service4.getClientId());
        }
    }

    // ===== Exception Tests - Null or Empty Service Definitions =====

    /**
     * Test missing service list
     */
    @Test(expected = IllegalArgumentException.class)
    public void testSetClientIdAndClientSecret_NullServiceDefinitions() throws Exception {
        // Act
        AuthUtil.setClientIdAndClientSecret(null, AUTH_SERVICE_NAME);

        // Assert - exception expected
    }

    @Test
    public void testSetClientIdAndClientSecret_NullServiceDefinitions_WithMessage() {
        // Act & Assert
        try {
            AuthUtil.setClientIdAndClientSecret(null, AUTH_SERVICE_NAME);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertEquals("Service Definition List cannot be null or empty", e.getMessage());
        } catch (Exception e) {
            fail("Expected IllegalArgumentException but got: " + e.getClass().getSimpleName());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetClientIdAndClientSecret_EmptyServiceDefinitions() throws Exception {
        // Arrange
        List<ServiceDefinition> emptyList = new ArrayList<>();

        // Act
        AuthUtil.setClientIdAndClientSecret(emptyList, AUTH_SERVICE_NAME);

        // Assert - exception expected
    }

    @Test
    public void testSetClientIdAndClientSecret_EmptyServiceDefinitions_WithMessage() {
        // Arrange
        List<ServiceDefinition> emptyList = new ArrayList<>();

        // Act & Assert
        try {
            AuthUtil.setClientIdAndClientSecret(emptyList, AUTH_SERVICE_NAME);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertEquals("Service Definition List cannot be null or empty", e.getMessage());
        } catch (Exception e) {
            fail("Expected IllegalArgumentException but got: " + e.getClass().getSimpleName());
        }
    }

    // ===== Exception Tests - Null or Empty Auth Service Name =====

    /**
     * Test missing service name
     */
    @Test(expected = IllegalArgumentException.class)
    public void testSetClientIdAndClientSecret_NullAuthServiceName() throws Exception {
        // Act
        AuthUtil.setClientIdAndClientSecret(serviceDefinitions, null);

        // Assert - exception expected
    }

    @Test
    public void testSetClientIdAndClientSecret_NullAuthServiceName_WithMessage() {
        // Act & Assert
        try {
            AuthUtil.setClientIdAndClientSecret(serviceDefinitions, null);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertEquals("Auth Service Name must be provided", e.getMessage());
        } catch (Exception e) {
            fail("Expected IllegalArgumentException but got: " + e.getClass().getSimpleName());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetClientIdAndClientSecret_EmptyAuthServiceName() throws Exception {
        // Act
        AuthUtil.setClientIdAndClientSecret(serviceDefinitions, "");

        // Assert - exception expected
    }

    @Test
    public void testSetClientIdAndClientSecret_EmptyAuthServiceName_WithMessage() {
        // Act & Assert
        try {
            AuthUtil.setClientIdAndClientSecret(serviceDefinitions, "");
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertEquals("Auth Service Name must be provided", e.getMessage());
        } catch (Exception e) {
            fail("Expected IllegalArgumentException but got: " + e.getClass().getSimpleName());
        }
    }

    @Test(expected = Exception.class)
    public void testSetClientIdAndClientSecret_WhitespaceAuthServiceName() throws Exception {
        // Act
        AuthUtil.setClientIdAndClientSecret(serviceDefinitions, "   ");

        // Assert - exception expected
    }

    // ===== Exception Tests - Service Not Found =====

    /**
     * Test missing auth service
     */
    @Test(expected = Exception.class)
    public void testSetClientIdAndClientSecret_ServiceNotFound() throws Exception {
        // Act
        AuthUtil.setClientIdAndClientSecret(serviceDefinitions, "non-existent-service");

        // Assert - exception expected
    }

    @Test
    public void testSetClientIdAndClientSecret_ServiceNotFound_WithMessage() {
        // Act & Assert
        try {
            AuthUtil.setClientIdAndClientSecret(serviceDefinitions, "non-existent-service");
            fail("Expected Exception to be thrown");
        } catch (Exception e) {
            assertTrue(e.getMessage().contains("Could not find auth service"));
            assertTrue(e.getMessage().contains("non-existent-service"));
            assertTrue(e.getMessage().contains("in list of services"));
        }
    }

    @Test(expected = Exception.class)
    public void testSetClientIdAndClientSecret_ServiceNotFound_CaseSensitive() throws Exception {
        // Arrange - Service name is "auth" but we search for something that doesn't match even case-insensitively
        
        // Act
        AuthUtil.setClientIdAndClientSecret(serviceDefinitions, "authentication");

        // Assert - exception expected
    }

    // ===== Edge Cases =====

    @Test
    public void testSetClientIdAndClientSecret_WithDifferentPlaceholders() throws Exception {
        // Arrange
        authService.setClientId("${param:custom-client-id}");
        authService.setClientSecret("${param:custom-client-secret}");

        try (MockedConstruction<ParameterStoreLookup> mockConstruction = mockConstruction(
                ParameterStoreLookup.class,
                (mock, context) -> {
                    when(mock.lookup("${param:custom-client-id}")).thenReturn("custom-id");
                    when(mock.lookup("${param:custom-client-secret}")).thenReturn("custom-secret");
                })) {

            // Act
            AuthUtil.setClientIdAndClientSecret(serviceDefinitions, AUTH_SERVICE_NAME);

            // Assert
            assertEquals("custom-id", authService.getClientId());
            assertEquals("custom-secret", authService.getClientSecret());
        }
    }

    @Test
    public void testSetClientIdAndClientSecret_WithPlainTextValues() throws Exception {
        // Arrange
        authService.setClientId("plain-text-id");
        authService.setClientSecret("plain-text-secret");

        try (MockedConstruction<ParameterStoreLookup> mockConstruction = mockConstruction(
                ParameterStoreLookup.class,
                (mock, context) -> {
                    when(mock.lookup("plain-text-id")).thenReturn("plain-text-id");
                    when(mock.lookup("plain-text-secret")).thenReturn("plain-text-secret");
                })) {

            // Act
            AuthUtil.setClientIdAndClientSecret(serviceDefinitions, AUTH_SERVICE_NAME);

            // Assert
            assertEquals("plain-text-id", authService.getClientId());
            assertEquals("plain-text-secret", authService.getClientSecret());
        }
    }

    @Test
    public void testSetClientIdAndClientSecret_ModifiesOriginalList() throws Exception {
        // Arrange
        String originalClientId = authService.getClientId();
        String originalClientSecret = authService.getClientSecret();

        try (MockedConstruction<ParameterStoreLookup> mockConstruction = mockConstruction(
                ParameterStoreLookup.class,
                (mock, context) -> {
                    when(mock.lookup(anyString())).thenReturn("new-value");
                })) {

            // Act
            AuthUtil.setClientIdAndClientSecret(serviceDefinitions, AUTH_SERVICE_NAME);

            // Assert - Verify the original object in the list is modified
            assertNotEquals(originalClientId, authService.getClientId());
            assertNotEquals(originalClientSecret, authService.getClientSecret());
            assertEquals("new-value", authService.getClientId());
            assertEquals("new-value", authService.getClientSecret());
        }
    }

    @Test
    public void testSetClientIdAndClientSecret_FirstMatchIsUsed() throws Exception {
        // Arrange - Add duplicate auth service names
        ServiceDefinition authService2 = new ServiceDefinition();
        authService2.setName(AUTH_SERVICE_NAME);
        authService2.setUri("https://auth2.example.com");
        authService2.setClientId("duplicate-id");
        authService2.setClientSecret("duplicate-secret");
        
        serviceDefinitions.add(authService2);

        try (MockedConstruction<ParameterStoreLookup> mockConstruction = mockConstruction(
                ParameterStoreLookup.class,
                (mock, context) -> {
                    when(mock.lookup(anyString())).thenReturn("resolved-value");
                })) {

            // Act
            AuthUtil.setClientIdAndClientSecret(serviceDefinitions, AUTH_SERVICE_NAME);

            // Assert - First match should be updated
            assertEquals("resolved-value", authService.getClientId());
            // Second one should not be updated
            assertEquals("duplicate-id", authService2.getClientId());
        }
    }

    @Test
    public void testDefaultAuthServiceName_Constant() {
        // Assert
        assertEquals("auth", AuthUtil.DEFAULT_AUTH_SERVICE_NAME);
    }

    // ===== Legacy Tests (kept for compatibility) =====

    /**
     * Test missing auth service
     */
    @Test(expected = Exception.class)
    public void missingAuthSetClientIdAndClientSecret() throws Exception {
        ServiceDefinition otherService = new ServiceDefinition();
        otherService.setName(OTHER_SERVICE_NAME);
        List<ServiceDefinition> serviceDefinitions = Arrays.asList(otherService);
        AuthUtil.setClientIdAndClientSecret(serviceDefinitions, AUTH_SERVICE_NAME);
    }

    /**
     * Test missing service list
     */
    @Test(expected = IllegalArgumentException.class)
    public void missingServiceListSetClientIdAndClientSecret() throws Exception {
        List<ServiceDefinition> serviceDefinitions = null;
        AuthUtil.setClientIdAndClientSecret(serviceDefinitions, AUTH_SERVICE_NAME);
    }

    /**
     * Test missing service name
     */
    @Test(expected = IllegalArgumentException.class)
    public void missingServiceNameSetClientIdAndClientSecret() throws Exception {
        ServiceDefinition authService = new ServiceDefinition();
        authService.setName(AUTH_SERVICE_NAME);
        authService.setClientId(CLIENT_ID);
        authService.setClientSecret(CLIENT_SECRET);
        ServiceDefinition otherService = new ServiceDefinition();
        otherService.setName(OTHER_SERVICE_NAME);
        List<ServiceDefinition> serviceDefinitions = Arrays.asList(authService, otherService);
        AuthUtil.setClientIdAndClientSecret(serviceDefinitions, null);
    }

    // ===== Helper Methods =====

    private ServiceDefinition createServiceDefinition(String name) {
        ServiceDefinition service = new ServiceDefinition();
        service.setName(name);
        service.setUri("https://" + name + ".example.com");
        service.setClientId(CLIENT_ID_PLACEHOLDER);
        service.setClientSecret(CLIENT_SECRET_PLACEHOLDER);
        return service;
    }
}
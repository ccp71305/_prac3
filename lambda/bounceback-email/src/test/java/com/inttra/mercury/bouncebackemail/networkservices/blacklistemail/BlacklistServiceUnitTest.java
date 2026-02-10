package com.inttra.mercury.bouncebackemail.networkservices.blacklistemail;

import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.MapperFeature;
import com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.model.BlacklistEmail;
import com.inttra.mercury.bouncebackemail.networkservices.blacklistemail.model.Token;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetEnvironmentVariable;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("BlacklistService - Unit Tests")
class BlacklistServiceUnitTest {

    private LambdaLogger logger;

    private MockedStatic<SSMParameterLookUp> mockedSSM;
    private MockedStatic<ClientBuilder> mockedClientBuilder;
    
    // ObjectMapper configured to ignore IS_GETTERS (like isValid()) but keep regular getters
    private static final ObjectMapper testMapper = new ObjectMapper()
        .configure(MapperFeature.AUTO_DETECT_IS_GETTERS, false);

    private static final String NETWORK_SERVICE_URI = "https://test.inttra.com";
    private static final String CLIENT_SECRET_PATH = "/test/secret/path";
    private static final String CLIENT_SECRET_VALUE = "test-secret-value";

    @BeforeEach
    void setUp() {
        // Initialize logger
        logger = mock(LambdaLogger.class);
        
        // Mock SSMParameterLookUp.getClientSecretFromSSM()
        mockedSSM = mockStatic(SSMParameterLookUp.class);
        mockedSSM.when(SSMParameterLookUp::getClientSecretFromSSM).thenReturn(CLIENT_SECRET_VALUE);
    }

    @AfterEach
    void tearDown() {
        if (mockedSSM != null) {
            mockedSSM.close();
        }
        if (mockedClientBuilder != null) {
            mockedClientBuilder.close();
        }
    }

    @Test
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = NETWORK_SERVICE_URI)
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = CLIENT_SECRET_PATH)
    @DisplayName("constructor - with valid configuration - should create instance")
    void constructor_withValidConfiguration_shouldCreateInstance() {
        // When
        BlacklistService result = assertDoesNotThrow(() -> new BlacklistService(logger));

        // Then
        assertNotNull(result);
    }

    @Test
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = NETWORK_SERVICE_URI)
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = CLIENT_SECRET_PATH)
    @DisplayName("constructor - with null logger - should create instance")
    void constructor_withNullLogger_shouldCreateInstance() {
        // When
        BlacklistService result = assertDoesNotThrow(() -> new BlacklistService(null));

        // Then
        assertNotNull(result);
    }

    @Test
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = CLIENT_SECRET_PATH)
    @DisplayName("constructor - with null NETWORK_SERVICE_URI - should throw Exception")
    void constructor_withNullNetworkServiceUri_shouldThrowException() {
        // Given

        // When & Then
        Exception exception = assertThrows(Exception.class, () -> new BlacklistService(logger));
        assertEquals("NETWORK_SERVICE_URI cannot be empty.", exception.getMessage());
    }

    @Test
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = "")
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = CLIENT_SECRET_PATH)
    @DisplayName("constructor - with empty NETWORK_SERVICE_URI - should throw Exception")
    void constructor_withEmptyNetworkServiceUri_shouldThrowException() {
        // Given

        // When & Then
        Exception exception = assertThrows(Exception.class, () -> new BlacklistService(logger));
        assertEquals("NETWORK_SERVICE_URI cannot be empty.", exception.getMessage());
    }

    @Test
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = NETWORK_SERVICE_URI)
    @DisplayName("constructor - with null CLIENT_SECRET_PATH - should throw Exception")
    void constructor_withNullClientSecretPath_shouldThrowException() {
        // Given

        // When & Then
        Exception exception = assertThrows(Exception.class, () -> new BlacklistService(logger));
        assertEquals("CLIENT_SECRET_PATH cannot be empty.", exception.getMessage());
    }

    @Test
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = NETWORK_SERVICE_URI)
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = "")
    @DisplayName("constructor - with empty CLIENT_SECRET_PATH - should throw Exception")
    void constructor_withEmptyClientSecretPath_shouldThrowException() {
        // Given

        // When & Then
        Exception exception = assertThrows(Exception.class, () -> new BlacklistService(logger));
        assertEquals("CLIENT_SECRET_PATH cannot be empty.", exception.getMessage());
    }

    @Test
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = NETWORK_SERVICE_URI)
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = CLIENT_SECRET_PATH)
    @DisplayName("constructor - with null client secret value from SSM - should throw Exception")
    void constructor_withNullClientSecretValue_shouldThrowException() {
        // Given
        mockedSSM.when(SSMParameterLookUp::getClientSecretFromSSM).thenReturn(null);

        // When & Then
        Exception exception = assertThrows(Exception.class, () -> new BlacklistService(logger));
        assertEquals("client secret value cannot be empty.", exception.getMessage());
    }

    @Test
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = NETWORK_SERVICE_URI)
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = CLIENT_SECRET_PATH)
    @DisplayName("constructor - with empty client secret value from SSM - should throw Exception")
    void constructor_withEmptyClientSecretValue_shouldThrowException() {
        // Given
        mockedSSM.when(SSMParameterLookUp::getClientSecretFromSSM).thenReturn("");

        // When & Then
        Exception exception = assertThrows(Exception.class, () -> new BlacklistService(logger));
        assertEquals("client secret value cannot be empty.", exception.getMessage());
    }

    @Test
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = NETWORK_SERVICE_URI)
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = CLIENT_SECRET_PATH)
    @DisplayName("addToBlacklist - with valid blacklist email - should return BlacklistEmail")
    void addToBlacklist_withValidBlacklistEmail_shouldReturnBlacklistEmail() throws Exception {
        // Given
        BlacklistService service = new BlacklistService(logger);
        
        BlacklistEmail inputEmail = new BlacklistEmail();
        inputEmail.setEmailAddress("test@example.com");
        inputEmail.setType("Bounce");
        inputEmail.setSubType("Permanent");
        inputEmail.setEmailMessageStorageLink(new ArrayList<>());
        
        BlacklistEmail expectedEmail = new BlacklistEmail();
        expectedEmail.setEmailAddress("test@example.com");
        expectedEmail.setType("Bounce");
        expectedEmail.setSubType("Permanent");
        expectedEmail.setCreatedOn(new Date());
        expectedEmail.setExpiresOn(new Date(Long.MAX_VALUE));

        // Mock ClientBuilder and related components
        Client mockClient = mock(Client.class);
        WebTarget mockWebTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);
        Response mockAuthResponse = mock(Response.class);
        
        mockedClientBuilder = mockStatic(ClientBuilder.class);
        mockedClientBuilder.when(ClientBuilder::newClient).thenReturn(mockClient);

        // Mock auth endpoint call (generateNewToken)
        when(mockClient.target(NETWORK_SERVICE_URI + "/auth")).thenReturn(mockWebTarget);
        when(mockWebTarget.request()).thenReturn(mockBuilder);
        when(mockBuilder.header(anyString(), anyString())).thenReturn(mockBuilder);
        
        Token mockToken = createValidToken();
        ObjectMapper om = testMapper;
        String tokenJson = om.writeValueAsString(mockToken);
        
        when(mockAuthResponse.readEntity(String.class)).thenReturn(tokenJson);
        when(mockBuilder.get()).thenReturn(mockAuthResponse);

        // Mock blacklist endpoint call
        WebTarget mockBlacklistTarget = mock(WebTarget.class);
        Invocation.Builder mockBlacklistBuilder = mock(Invocation.Builder.class);
        
        when(mockClient.target(NETWORK_SERVICE_URI + "/network/blacklist-email/add")).thenReturn(mockBlacklistTarget);
        when(mockBlacklistTarget.request((MediaType) any())).thenReturn(mockBlacklistBuilder);
        when(mockBlacklistBuilder.header(anyString(), anyString())).thenReturn(mockBlacklistBuilder);
        
        String responseJson = om.writeValueAsString(expectedEmail);
        when(mockBlacklistBuilder.post(any(Entity.class), any(Class.class))).thenReturn(responseJson);

        // When
        BlacklistEmail result = service.addToBlacklist(inputEmail);

        // Then
        assertNotNull(result);
        assertEquals("test@example.com", result.getEmailAddress());
        assertEquals("Bounce", result.getType());
        assertEquals("Permanent", result.getSubType());
        verify(logger, times(2)).log(anyString());
    }

    @Test
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = NETWORK_SERVICE_URI)
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = CLIENT_SECRET_PATH)
    @DisplayName("addToBlacklist - with token already cached - should reuse cached token")
    void addToBlacklist_withCachedToken_shouldReuseCachedToken() throws Exception {
        // Given
        BlacklistService service = new BlacklistService(logger);
        
        BlacklistEmail inputEmail = new BlacklistEmail();
        inputEmail.setEmailAddress("test@example.com");
        inputEmail.setType("Bounce");
        inputEmail.setSubType("Permanent");
        inputEmail.setEmailMessageStorageLink(new ArrayList<>());
        
        BlacklistEmail expectedEmail = new BlacklistEmail();
        expectedEmail.setEmailAddress("test@example.com");

        Client mockClient = mock(Client.class);
        WebTarget mockWebTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);
        Response mockAuthResponse = mock(Response.class);
        
        mockedClientBuilder = mockStatic(ClientBuilder.class);
        mockedClientBuilder.when(ClientBuilder::newClient).thenReturn(mockClient);

        // Mock auth endpoint call for first token generation
        when(mockClient.target(NETWORK_SERVICE_URI + "/auth")).thenReturn(mockWebTarget);
        when(mockWebTarget.request()).thenReturn(mockBuilder);
        when(mockBuilder.header(anyString(), anyString())).thenReturn(mockBuilder);
        
        Token mockToken = createValidToken();
        ObjectMapper om = testMapper;
        String tokenJson = om.writeValueAsString(mockToken);
        
        when(mockAuthResponse.readEntity(String.class)).thenReturn(tokenJson);
        when(mockBuilder.get()).thenReturn(mockAuthResponse);

        // Mock blacklist endpoint call
        WebTarget mockBlacklistTarget = mock(WebTarget.class);
        Invocation.Builder mockBlacklistBuilder = mock(Invocation.Builder.class);
        
        when(mockClient.target(NETWORK_SERVICE_URI + "/network/blacklist-email/add")).thenReturn(mockBlacklistTarget);
        when(mockBlacklistTarget.request((MediaType) any())).thenReturn(mockBlacklistBuilder);
        when(mockBlacklistBuilder.header(anyString(), anyString())).thenReturn(mockBlacklistBuilder);
        
        String responseJson = om.writeValueAsString(expectedEmail);
        when(mockBlacklistBuilder.post(any(Entity.class), any(Class.class))).thenReturn(responseJson);

        // When - call twice to test token caching
        BlacklistEmail result1 = service.addToBlacklist(inputEmail);
        BlacklistEmail result2 = service.addToBlacklist(inputEmail);

        // Then
        assertNotNull(result1);
        assertNotNull(result2);
        // Token should be generated once and reused
        verify(mockBuilder, times(1)).get();
    }

    @Test
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = NETWORK_SERVICE_URI)
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = CLIENT_SECRET_PATH)
    @DisplayName("addToBlacklist - with JsonProcessingException during serialization - should throw exception")
    void addToBlacklist_withJsonProcessingExceptionDuringSerialization_shouldThrowException() throws Exception {
        // Given
        BlacklistService service = new BlacklistService(logger);
        
        // Create a blacklist email that would cause JSON processing issues
        BlacklistEmail inputEmail = mock(BlacklistEmail.class);
        when(inputEmail.getEmailAddress()).thenThrow(new RuntimeException("Serialization error"));

        Client mockClient = mock(Client.class);
        WebTarget mockWebTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);
        Response mockAuthResponse = mock(Response.class);
        
        mockedClientBuilder = mockStatic(ClientBuilder.class);
        mockedClientBuilder.when(ClientBuilder::newClient).thenReturn(mockClient);

        when(mockClient.target(NETWORK_SERVICE_URI + "/auth")).thenReturn(mockWebTarget);
        when(mockWebTarget.request()).thenReturn(mockBuilder);
        when(mockBuilder.header(anyString(), anyString())).thenReturn(mockBuilder);
        
        Token mockToken = createValidToken();
        ObjectMapper om = testMapper;
        String tokenJson = om.writeValueAsString(mockToken);
        
        when(mockAuthResponse.readEntity(String.class)).thenReturn(tokenJson);
        when(mockBuilder.get()).thenReturn(mockAuthResponse);

        // When & Then
        assertThrows(Exception.class, () -> service.addToBlacklist(inputEmail));
    }

    @Test
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = NETWORK_SERVICE_URI)
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = CLIENT_SECRET_PATH)
    @DisplayName("addToBlacklist - with expired token - should generate new token")
    void addToBlacklist_withExpiredToken_shouldGenerateNewToken() throws Exception {
        // Given
        BlacklistService service = new BlacklistService(logger);
        
        BlacklistEmail inputEmail = new BlacklistEmail();
        inputEmail.setEmailAddress("test@example.com");
        inputEmail.setType("Bounce");
        inputEmail.setSubType("Permanent");
        inputEmail.setEmailMessageStorageLink(new ArrayList<>());
        
        BlacklistEmail expectedEmail = new BlacklistEmail();
        expectedEmail.setEmailAddress("test@example.com");

        Client mockClient = mock(Client.class);
        WebTarget mockWebTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);
        Response mockAuthResponse = mock(Response.class);
        
        mockedClientBuilder = mockStatic(ClientBuilder.class);
        mockedClientBuilder.when(ClientBuilder::newClient).thenReturn(mockClient);

        when(mockClient.target(NETWORK_SERVICE_URI + "/auth")).thenReturn(mockWebTarget);
        when(mockWebTarget.request()).thenReturn(mockBuilder);
        when(mockBuilder.header(anyString(), anyString())).thenReturn(mockBuilder);
        
        // First token is expired, second token is valid
        Token expiredToken = createExpiredToken();
        Token validToken = createValidToken();
        ObjectMapper om = testMapper;
        String expiredTokenJson = om.writeValueAsString(expiredToken);
        String validTokenJson = om.writeValueAsString(validToken);
        
        when(mockAuthResponse.readEntity(String.class))
            .thenReturn(expiredTokenJson)
            .thenReturn(validTokenJson);
        when(mockBuilder.get()).thenReturn(mockAuthResponse);

        WebTarget mockBlacklistTarget = mock(WebTarget.class);
        Invocation.Builder mockBlacklistBuilder = mock(Invocation.Builder.class);
        
        when(mockClient.target(NETWORK_SERVICE_URI + "/network/blacklist-email/add")).thenReturn(mockBlacklistTarget);
        when(mockBlacklistTarget.request(MediaType.APPLICATION_JSON_TYPE)).thenReturn(mockBlacklistBuilder);
        when(mockBlacklistBuilder.header(anyString(), anyString())).thenReturn(mockBlacklistBuilder);
        
        String responseJson = om.writeValueAsString(expectedEmail);
        when(mockBlacklistBuilder.post(any(Entity.class), any(Class.class))).thenReturn(responseJson);

        // When - call twice, first with expired token, second should generate new token
        BlacklistEmail result1 = service.addToBlacklist(inputEmail);
        BlacklistEmail result2 = service.addToBlacklist(inputEmail);

        // Then
        assertNotNull(result1);
        assertNotNull(result2);
        // Should generate token twice (once expired, once valid)
        verify(mockBuilder, times(2)).get();
    }

    @Test
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = NETWORK_SERVICE_URI)
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = CLIENT_SECRET_PATH)
    @DisplayName("addToBlacklist - with null token from generateNewToken - should handle gracefully")
    void addToBlacklist_withNullTokenFromGenerate_shouldHandleGracefully() throws Exception {
        // Given
        BlacklistService service = new BlacklistService(logger);
        
        BlacklistEmail inputEmail = new BlacklistEmail();
        inputEmail.setEmailAddress("test@example.com");
        inputEmail.setType("Bounce");
        inputEmail.setSubType("Permanent");
        inputEmail.setEmailMessageStorageLink(new ArrayList<>());

        Client mockClient = mock(Client.class);
        WebTarget mockWebTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);
        Response mockAuthResponse = mock(Response.class);
        
        mockedClientBuilder = mockStatic(ClientBuilder.class);
        mockedClientBuilder.when(ClientBuilder::newClient).thenReturn(mockClient);

        when(mockClient.target(NETWORK_SERVICE_URI + "/auth")).thenReturn(mockWebTarget);
        when(mockWebTarget.request()).thenReturn(mockBuilder);
        when(mockBuilder.header(anyString(), anyString())).thenReturn(mockBuilder);
        
        // Return invalid JSON that causes token to be null
        when(mockAuthResponse.readEntity(String.class)).thenReturn("invalid json");
        when(mockBuilder.get()).thenReturn(mockAuthResponse);

        // When & Then - should throw NullPointerException when trying to use null token
        assertThrows(Exception.class, () -> service.addToBlacklist(inputEmail));
    }

    @Test
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = NETWORK_SERVICE_URI)
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = CLIENT_SECRET_PATH)
    @DisplayName("JsonToString - with valid object - should return JSON string")
    void jsonToString_withValidObject_shouldReturnJsonString() throws Exception {
        // Given
        BlacklistService service = new BlacklistService(logger);
        BlacklistEmail email = new BlacklistEmail();
        email.setEmailAddress("test@example.com");
        
        // When - use reflection to call private method
        java.lang.reflect.Method method = BlacklistService.class.getDeclaredMethod("JsonToString", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(service, email);
        
        // Then
        assertNotNull(result);
        assert(result.contains("test@example.com"));
    }

    @Test
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = NETWORK_SERVICE_URI)
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = CLIENT_SECRET_PATH)
    @DisplayName("JsonToString - with null object - should return null")
    void jsonToString_withNullObject_shouldReturnNull() throws Exception {
        // Given
        BlacklistService service = new BlacklistService(logger);
        
        // When - use reflection to call private method
        java.lang.reflect.Method method = BlacklistService.class.getDeclaredMethod("JsonToString", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(service, (Object) null);
        
        // Then
        // ObjectMapper.writeValueAsString(null) returns "null", not null
        assertEquals("null", result);
    }

    @Test
    @SetEnvironmentVariable(key = "NETWORK_SERVICE_URI", value = NETWORK_SERVICE_URI)
    @SetEnvironmentVariable(key = "CLIENT_SECRET_PATH", value = CLIENT_SECRET_PATH)
    @DisplayName("getToken - with null token - should generate new token")
    void getToken_withNullToken_shouldGenerateNewToken() throws Exception {
        // Given
        BlacklistService service = new BlacklistService(logger);
        
        Client mockClient = mock(Client.class);
        WebTarget mockWebTarget = mock(WebTarget.class);
        Invocation.Builder mockBuilder = mock(Invocation.Builder.class);
        Response mockAuthResponse = mock(Response.class);
        
        mockedClientBuilder = mockStatic(ClientBuilder.class);
        mockedClientBuilder.when(ClientBuilder::newClient).thenReturn(mockClient);

        when(mockClient.target(NETWORK_SERVICE_URI + "/auth")).thenReturn(mockWebTarget);
        when(mockWebTarget.request()).thenReturn(mockBuilder);
        when(mockBuilder.header(anyString(), anyString())).thenReturn(mockBuilder);
        
        Token mockToken = createValidToken();
        ObjectMapper om = testMapper;
        String tokenJson = om.writeValueAsString(mockToken);
        
        when(mockAuthResponse.readEntity(String.class)).thenReturn(tokenJson);
        when(mockBuilder.get()).thenReturn(mockAuthResponse);
        
        // When - use reflection to call private getToken method
        java.lang.reflect.Method method = BlacklistService.class.getDeclaredMethod("getToken");
        method.setAccessible(true);
        Token result = (Token) method.invoke(service);
        
        // Then
        assertNotNull(result);
        assertEquals("test-access-token", result.getAccessToken());
        assertEquals("Bearer", result.getTokenType());
    }

    // Helper methods
    private Token createValidToken() {
        Token token = new Token();
        token.setAccessToken("test-access-token");
        token.setTokenType("Bearer");
        token.setTokenExpiryType("FixedTimeout");
        token.setTokenTtl(3600); // 1 hour
        token.setTokenGeneratedUtc(new Date()); // Current time
        token.setClientId("blacklist_client");
        return token;
    }

    private Token createExpiredToken() {
        Token token = new Token();
        token.setAccessToken("expired-access-token");
        token.setTokenType("Bearer");
        token.setTokenExpiryType("FixedTimeout");
        token.setTokenTtl(0); // Already expired
        token.setTokenGeneratedUtc(new Date(System.currentTimeMillis() - 10000)); // 10 seconds ago
        token.setClientId("blacklist_client");
        return token;
    }
}

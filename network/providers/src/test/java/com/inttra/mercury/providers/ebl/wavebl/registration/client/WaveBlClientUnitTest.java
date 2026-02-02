package com.inttra.mercury.providers.ebl.wavebl.registration.client;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.OrganizationFormAdto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLRegistrationFormRequestDto;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.dto.WaveBLResponse;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.ResponseProcessingException;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Optional;

import static com.inttra.mercury.providers.ebl.wavebl.common.Constants.WAVE_BL_SERVER_ERROR_CODE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("WaveBlClient - Unit Tests")
class WaveBlClientUnitTest {

    private static final String WAVE_BL_URL = "https://wavebl.example.com/register";
    private static final String CLIENT_SECRET_VALID = "-----BEGIN PRIVATE KEY-----\n" +
            "MIIEpAIBAAKCAQEA2g0HhmBfeYINRNOK+g9RdjgDcJVCUSVvuUyyarfTbhjTrT36mL3bbz2/DivcPB+VyowfiaBPOzhNi+CC9rCvHs/LvDIaVEGePFguMkEahVUE8N2bbeAXXg8vqGd/LomL8Rr0IXI6c2HLqR04Xa01a/A+9Lv/tyPkEPzJnwLNPUq3pqU0IeaG9S4O2T7JntKfD+QrIoIqvOyUZs8sPSgBfr36DgY2U0qQv8i2jgfPu3zKa+szW1WkoF+K9x4HnPpqpRm5jl1fZbaqF57/ZPlJoFHJM6O4TNy4cOWzDVK9bN9qsX1kU8mX9MJ0mLlyVqLCAL8/x0AiizzGulmxveQiSwIDAQABAoIBAEgQBEuhsAv9Mhtr+kM4KsjyLBjaC0e8IpdPxKtGQ2bgZ5yaniY6oLm741dwoWFxYtTEyGt4gpbkvaQbt8yFieqZ7BAvUspDwWLaFbJgF7624WIlKwf+Blr8k9iJE9wycwBk0wf2s2CMkn06ffVfmAcrJ/ND6ngBMY93q76Uc3XsjmaIvm3fz9SxWzDasHI5AS/4HEXoL9wxu50ItufKJhS8JBG7f52tGHugm/23QBsrRVnRdM7VmQzISINa2nKN1k90xeSkpCQ7MeJjtDsc9wsNxci4DYadPt1PwpB5WFj31iuWls1zeUM7SRPsYHhTc1lNn3m0aEG61fLFCYmyQykCgYEA6cuw/qeycrK9HaGiIb0SxMbx8gRcBTe21oehhBLlSfSlh+XgDYqheSB/Oae7TP1UGYSVt3IdFopyyf3pKUZ97/hzzNXz9RIb+DfiPXNgBcuHdgz1NsGuBK/dj9nOV+pTm638f3Md6J1Se2JVQc4k32NwEBh1p19ZAXoaOzZ7FeUCgYEA7sKIc0lQmm3mRsbOsj+mislu5J6WOPJ8lCC5zV37fmevpOZUvHGQxw0vLppa9NH/4jzKqun8ATcuX18rakncDcb7LNMkLcnLxK8OsgBV2ysxjAhp5wG8QmvjWDudWYh0J/NuhZZ52F7ppvs0lmjXAjMEK4rEK4GFelHP2+iU1G8CgYAHNa3WnItHODXWxRY/3hnHEa+CXBoOWyJ7SSF09jQ17KJyJ2eaY00JdDQYLhD7ldBTHSCU0KMO/+P8UKUxDahyjwHbLjngs9dC9041wOoUI6ugu1OQhbZ9FINLnVbcpTBA28Oulnk0pC1X+rdQWTAP53wcMvTl3W3cOsy2SL7Q9QKBgQCyeD8+zeKuTNAAv8LpgqKew4tc4R4xWzC8GOpKFKJVDnRAsttMMSejYruN/ltW/VJkbkSgFV8GGZVUPPNa8/LFaaN/EiTNBTaHwsMdUxraRSM4JWHkB2wNyk+aOJWZw2HwKwrGWICjt+63nrbkZ2Gwhynq0kNosdxwXo8dNnFpiQKBgQCyFAwZOj1oPcaWUbgzAijtENMMoGlPjZioCjlKO+fY3HkLVpVjX+vptInnQkCGhKGZmmR4gRK9Y+JUL96h0C8Pr1oXdEIgnwg90n2JVJJbfgkZ3hJpIhDi9CXoaUMZJzW1P8cJD56aFLAXQUVUaG44B6e3vUgUKt60Thb53q6vAg==\n" +
            "-----END PRIVATE KEY-----";

    private Client client;
    private ServiceDefinition serviceDefinition;
    private WebTarget webTarget;
    private Invocation.Builder requestBuilder;
    private Response response;

    private WaveBlClient waveBlClient;
    private WaveBLRegistrationFormRequestDto testPayload;

    @BeforeEach
    void setUp() throws Exception {
        // Setup manual mocks
        client = mock(Client.class);
        serviceDefinition = mock(ServiceDefinition.class);
        webTarget = mock(WebTarget.class);
        requestBuilder = mock(Invocation.Builder.class);
        response = mock(Response.class);

        // Setup service definition
        when(serviceDefinition.getUri()).thenReturn(WAVE_BL_URL);
        when(serviceDefinition.getClientSecret()).thenReturn(CLIENT_SECRET_VALID);

        // Setup standard Jersey client chain
        when(client.target(WAVE_BL_URL)).thenReturn(webTarget);
        when(webTarget.register(any(Class.class))).thenReturn(webTarget);
        when(webTarget.request(MediaType.APPLICATION_JSON_TYPE)).thenReturn(requestBuilder);

        // Create WaveBlClient instance - uses real RSA class with test key
        waveBlClient = new WaveBlClient(client, serviceDefinition);

        // Create test payload
        testPayload = new WaveBLRegistrationFormRequestDto();
        testPayload.setThirdPartyId("1000");
        testPayload.setThirdParty("INTTRA");
        testPayload.setCampaign("INTTRA");
        testPayload.setRequestToken("test-token-123");

        OrganizationFormAdto organization = new OrganizationFormAdto();
        organization.setName("Test Company");
        organization.setCountry("US");
        organization.setMainIndustry("Shipping");
        testPayload.setOrganization(organization);
    }

    @Test
    @DisplayName("registerWaveBlBusinessUnit - with successful response - should return WaveBLResponse")
    void registerWaveBlBusinessUnit_withSuccessfulResponse_shouldReturnWaveBLResponse() {
        // Given
        String responseJson = "{\"errorCode\":0,\"errorMessage\":\"Success\"}";
        when(requestBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getEntity()).thenReturn(responseJson);
        when(response.readEntity(String.class)).thenReturn(responseJson);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertTrue(result.isPresent());
        assertEquals(0, result.get().getErrorCode());
        assertEquals("Success", result.get().getErrorMessage());
        verify(requestBuilder, times(1)).post(any(Entity.class));
    }

    @Test
    @DisplayName("registerWaveBlBusinessUnit - with error response - should return error WaveBLResponse")
    void registerWaveBlBusinessUnit_withErrorResponse_shouldReturnErrorWaveBLResponse() {
        // Given
        String responseJson = "{\"errorCode\":400,\"errorMessage\":\"Bad Request\",\"exception\":\"ValidationException\"}";
        when(requestBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getEntity()).thenReturn(responseJson);
        when(response.readEntity(String.class)).thenReturn(responseJson);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertTrue(result.isPresent());
        assertEquals(400, result.get().getErrorCode());
        assertEquals("Bad Request", result.get().getErrorMessage());
        assertEquals("ValidationException", result.get().getException());
    }

    @Test
    @DisplayName("registerWaveBlBusinessUnit - with null response entity - should return empty Optional")
    void registerWaveBlBusinessUnit_withNullResponseEntity_shouldReturnEmptyOptional() {
        // Given
        when(requestBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getEntity()).thenReturn(null);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("registerWaveBlBusinessUnit - with null response - should return empty Optional")
    void registerWaveBlBusinessUnit_withNullResponse_shouldReturnEmptyOptional() {
        // Given
        when(requestBuilder.post(any(Entity.class))).thenReturn(null);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("registerWaveBlBusinessUnit - with invalid JSON response - should build error response with status code")
    void registerWaveBlBusinessUnit_withInvalidJsonResponse_shouldBuildErrorResponseWithStatusCode() {
        // Given
        String invalidJson = "Not a valid JSON response";
        when(requestBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getEntity()).thenReturn(invalidJson);
        when(response.readEntity(String.class)).thenReturn(invalidJson);
        when(response.getStatus()).thenReturn(500);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertTrue(result.isPresent());
        assertEquals(500, result.get().getErrorCode());
        assertEquals(invalidJson, result.get().getErrorMessage());
    }

    @Test
    @DisplayName("registerWaveBlBusinessUnit - with empty string response - should build error response")
    void registerWaveBlBusinessUnit_withEmptyStringResponse_shouldBuildErrorResponse() {
        // Given
        String emptyResponse = "";
        when(requestBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getEntity()).thenReturn(emptyResponse);
        when(response.readEntity(String.class)).thenReturn(emptyResponse);
        when(response.getStatus()).thenReturn(502);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertTrue(result.isPresent());
        assertEquals(502, result.get().getErrorCode());
        assertEquals("", result.get().getErrorMessage());
    }

    @Test
    @DisplayName("registerWaveBlBusinessUnit - with ResponseProcessingException - should return error response from exception")
    void registerWaveBlBusinessUnit_withResponseProcessingException_shouldReturnErrorResponseFromException() {
        // Given
        Response exceptionResponse = mock(Response.class);
        String responseJson = "{\"errorCode\":503,\"errorMessage\":\"Service Unavailable\"}";
        when(exceptionResponse.getEntity()).thenReturn(responseJson);
        when(exceptionResponse.readEntity(String.class)).thenReturn(responseJson);

        ResponseProcessingException exception = new ResponseProcessingException(exceptionResponse, "Processing failed");
        when(requestBuilder.post(any(Entity.class))).thenThrow(exception);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertTrue(result.isPresent());
        assertEquals(503, result.get().getErrorCode());
        assertEquals("Service Unavailable", result.get().getErrorMessage());
    }

    @Test
    @DisplayName("registerWaveBlBusinessUnit - with ResponseProcessingException and null entity - should return empty Optional")
    void registerWaveBlBusinessUnit_withResponseProcessingExceptionAndNullEntity_shouldReturnEmptyOptional() {
        // Given
        Response exceptionResponse = mock(Response.class);
        when(exceptionResponse.getEntity()).thenReturn(null);

        ResponseProcessingException exception = new ResponseProcessingException(exceptionResponse, "Processing failed");
        when(requestBuilder.post(any(Entity.class))).thenThrow(exception);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("registerWaveBlBusinessUnit - with ProcessingException - should return server error response")
    void registerWaveBlBusinessUnit_withProcessingException_shouldReturnServerErrorResponse() {
        // Given
        ProcessingException exception = new ProcessingException("Connection timeout");
        when(requestBuilder.post(any(Entity.class))).thenThrow(exception);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertTrue(result.isPresent());
        assertEquals(WAVE_BL_SERVER_ERROR_CODE, result.get().getErrorCode());
    }

    @Test
    @DisplayName("registerWaveBlBusinessUnit - with generic Exception - should return empty Optional")
    void registerWaveBlBusinessUnit_withGenericException_shouldReturnEmptyOptional() {
        // Given
        RuntimeException exception = new RuntimeException("Unexpected error");
        when(requestBuilder.post(any(Entity.class))).thenThrow(exception);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("registerWaveBlBusinessUnit - verifies JWT token is generated and posted")
    void registerWaveBlBusinessUnit_verifiesJwtTokenIsGeneratedAndPosted() {
        // Given
        String responseJson = "{\"errorCode\":0}";
        when(requestBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getEntity()).thenReturn(responseJson);
        when(response.readEntity(String.class)).thenReturn(responseJson);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        verify(requestBuilder).post(any(Entity.class));
        assertNotNull(result);
        assertTrue(result.isPresent());
    }

    @Test
    @DisplayName("generateJwtToken - with valid payload - should generate JWT token successfully")
    void generateJwtToken_withValidPayload_shouldGenerateJwtTokenSuccessfully() throws Exception {
        // Given
        String responseJson = "{\"errorCode\":0}";
        when(requestBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getEntity()).thenReturn(responseJson);
        when(response.readEntity(String.class)).thenReturn(responseJson);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertTrue(result.isPresent());
        // JWT generation happens internally and is verified by successful execution
    }

    @Test
    @DisplayName("generateJwtToken - with RSA key generation failure - should throw RuntimeException")
    void generateJwtToken_withRsaKeyGenerationFailure_shouldThrowRuntimeException() throws Exception {
        // Given
        RSA mockRsa = mock(RSA.class);
        when(mockRsa.getPrivateKeyFromString(anyString()))
                .thenThrow(new GeneralSecurityException("Invalid key format"));
        
        // Use reflection to inject mock RSA
        java.lang.reflect.Field rsaField = WaveBlClient.class.getDeclaredField("rsa");
        rsaField.setAccessible(true);
        rsaField.set(waveBlClient, mockRsa);

        // When/Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            waveBlClient.registerWaveBlBusinessUnit(testPayload);
        });

        assertEquals("Error when generate token", exception.getMessage());
        assertTrue(exception.getCause() instanceof GeneralSecurityException);
    }

    @Test
    @DisplayName("generateJwtToken - with IOException from RSA - should throw RuntimeException")
    void generateJwtToken_withIoExceptionFromRsa_shouldThrowRuntimeException() throws Exception {
        // Given
        RSA mockRsa = mock(RSA.class);
        when(mockRsa.getPrivateKeyFromString(anyString()))
                .thenThrow(new IOException("Key read error"));
        
        // Use reflection to inject mock RSA
        java.lang.reflect.Field rsaField = WaveBlClient.class.getDeclaredField("rsa");
        rsaField.setAccessible(true);
        rsaField.set(waveBlClient, mockRsa);

        // When/Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            waveBlClient.registerWaveBlBusinessUnit(testPayload);
        });

        assertEquals("Error when generate token", exception.getMessage());
        assertTrue(exception.getCause() instanceof IOException);
    }

    @Test
    @DisplayName("buildWaveBLResponse - with null response - should return empty Optional")
    void buildWaveBLResponse_withNullResponse_shouldReturnEmptyOptional() {
        // Given
        when(requestBuilder.post(any(Entity.class))).thenReturn(null);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("buildWaveBLResponse - with response having null entity - should return empty Optional")
    void buildWaveBLResponse_withResponseHavingNullEntity_shouldReturnEmptyOptional() {
        // Given
        when(requestBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getEntity()).thenReturn(null);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("buildWaveBLResponse - with valid JSON - should parse successfully")
    void buildWaveBLResponse_withValidJson_shouldParseSuccessfully() {
        // Given
        String validJson = "{\"errorCode\":0,\"errorMessage\":\"Success\",\"exception\":null}";
        when(requestBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getEntity()).thenReturn(validJson);
        when(response.readEntity(String.class)).thenReturn(validJson);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertTrue(result.isPresent());
        assertEquals(0, result.get().getErrorCode());
        assertEquals("Success", result.get().getErrorMessage());
    }

    @Test
    @DisplayName("buildWaveBLResponse - with exception during JSON parsing - should build error response")
    void buildWaveBLResponse_withExceptionDuringJsonParsing_shouldBuildErrorResponse() {
        // Given
        String malformedJson = "{malformed json";
        when(requestBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getEntity()).thenReturn(malformedJson);
        when(response.readEntity(String.class)).thenReturn(malformedJson);
        when(response.getStatus()).thenReturn(400);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertTrue(result.isPresent());
        assertEquals(400, result.get().getErrorCode());
        assertEquals(malformedJson, result.get().getErrorMessage());
    }

    @Test
    @DisplayName("constructor - initializes with correct parameters")
    void constructor_initializesWithCorrectParameters() {
        // Given
        ServiceDefinition newServiceDefinition = mock(ServiceDefinition.class);
        when(newServiceDefinition.getUri()).thenReturn(WAVE_BL_URL);
        when(newServiceDefinition.getClientSecret()).thenReturn(CLIENT_SECRET_VALID);
        
        // When
        WaveBlClient newClient = new WaveBlClient(client, newServiceDefinition);

        // Then
        assertNotNull(newClient);
        verify(newServiceDefinition, times(1)).getUri();
    }

    @Test
    @DisplayName("registerWaveBlBusinessUnit - with complex payload - should handle all fields")
    void registerWaveBlBusinessUnit_withComplexPayload_shouldHandleAllFields() {
        // Given
        WaveBLRegistrationFormRequestDto complexPayload = new WaveBLRegistrationFormRequestDto();
        complexPayload.setThirdPartyId("12345");
        complexPayload.setThirdParty("INTTRA");
        complexPayload.setCampaign("TestCampaign");
        complexPayload.setRequestToken("complex-token-456");

        OrganizationFormAdto org = new OrganizationFormAdto();
        org.setName("Complex Company");
        org.setCountry("GB");
        org.setMainIndustry("Logistics");
        complexPayload.setOrganization(org);

        String responseJson = "{\"errorCode\":0,\"errorMessage\":\"Registration successful\"}";
        when(requestBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getEntity()).thenReturn(responseJson);
        when(response.readEntity(String.class)).thenReturn(responseJson);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(complexPayload);

        // Then
        assertTrue(result.isPresent());
        assertEquals(0, result.get().getErrorCode());
        assertEquals("Registration successful", result.get().getErrorMessage());
    }

    @Test
    @DisplayName("registerWaveBlBusinessUnit - verifies MultiPartFeature is registered")
    void registerWaveBlBusinessUnit_verifiesMultiPartFeatureIsRegistered() {
        // Given
        String responseJson = "{\"errorCode\":0}";
        when(requestBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getEntity()).thenReturn(responseJson);
        when(response.readEntity(String.class)).thenReturn(responseJson);

        // When
        waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        verify(client).target(WAVE_BL_URL);
        verify(webTarget).register(any(Class.class));
        verify(webTarget).request(MediaType.APPLICATION_JSON_TYPE);
    }

    @Test
    @DisplayName("registerWaveBlBusinessUnit - with null errorMessage in response - should handle gracefully")
    void registerWaveBlBusinessUnit_withNullErrorMessageInResponse_shouldHandleGracefully() {
        // Given
        String responseJson = "{\"errorCode\":200}";
        when(requestBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getEntity()).thenReturn(responseJson);
        when(response.readEntity(String.class)).thenReturn(responseJson);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertTrue(result.isPresent());
        assertEquals(200, result.get().getErrorCode());
    }

    @Test
    @DisplayName("registerWaveBlBusinessUnit - with readEntity throwing exception - should build error response")
    void registerWaveBlBusinessUnit_withReadEntityThrowingException_shouldBuildErrorResponse() {
        // Given
        when(requestBuilder.post(any(Entity.class))).thenReturn(response);
        when(response.getEntity()).thenReturn("some entity");
        when(response.readEntity(String.class)).thenThrow(new RuntimeException("Read failed"));
        when(response.getStatus()).thenReturn(500);

        // When
        Optional<WaveBLResponse> result = waveBlClient.registerWaveBlBusinessUnit(testPayload);

        // Then
        assertTrue(result.isPresent());
        assertEquals(500, result.get().getErrorCode());
    }
}

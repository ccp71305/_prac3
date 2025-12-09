package com.inttra.mercury.oceanschedules.process.common.networkservices.messageRegister;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.messageRegister.model.RegisterRequest;
import com.inttra.mercury.oceanschedules.process.common.networkservices.messageRegister.model.RegisterResponseEnum;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import jakarta.ws.rs.core.GenericType;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class MessageRegisterServiceTest {
    private static final String messageKey = "key";
    private static final String responseKey = "response";
    private static final String created = "CREATED";
    private static final String retry = "RETRY";
    private static final String updated = "UPDATED";
    private static final String inconsistent = "INCONSISTENT";
    private static final String other = "OTHER";
    private static final String SERVICE_URI = "http://test-message-register-url";
    private static final int DEFAULT_START_TIMEOUT = 5 * 60; // 5 minutes
    private static final int DEFAULT_END_TIMEOUT = 1; // 1 second

    @Mock
    private NetworkServiceClient networkServiceClient;

    @Mock
    private ServiceDefinition messageRegisterDefinition;

    private MessageRegisterService messageRegisterService;

    @Before
    public void setUp() throws Exception {
        when(messageRegisterDefinition.getUri()).thenReturn(SERVICE_URI);
        messageRegisterService = new MessageRegisterService(messageRegisterDefinition, networkServiceClient);
    }

    /**
     * Test condition when CREATED is given in response
     */
    @Test
    public void blockMessageCreatedResponse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, created);
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertTrue(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test condition when RETRY is given in response
     */
    @Test
    public void blockMessageRetryResponse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, retry);
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertFalse(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test condition when NULL response
     */
    @Test
    public void blockMessageNullResponse() {
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(null);

        assertFalse(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test condition when EMPTY response
     */
    @Test
    public void blockMessageEmptyResponse() {
        Map<String, String> responseMap = new HashMap<>();
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertFalse(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test condition when unknown response
     */
    @Test
    public void blockMessageUnknownResponse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, other);
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertFalse(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test condition when messages is released from it's block
     */
    @Test
    public void releaseMessageValidResponse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, updated);
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertTrue(messageRegisterService.releaseMessage(messageKey));
    }

    /**
     * Test condition when messages is released from it's block
     */
    @Test
    public void releaseMessageWithInconsistentResponse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, inconsistent);
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertTrue(messageRegisterService.releaseMessage(messageKey));
    }

    /**
     * Test condition when result is null
     */
    @Test
    public void releaseMessageWithNullResponse() {
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(null);

        assertFalse(messageRegisterService.releaseMessage(messageKey));
    }

    // ===== Additional Tests for blockMessage(String) =====

    /**
     * Test that blockMessage passes correct default timeout parameter
     */
    @Test
    public void blockMessage_PassesCorrectDefaultTimeout() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, created);
        ArgumentCaptor<RegisterRequest> requestCaptor = ArgumentCaptor.forClass(RegisterRequest.class);
        
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        messageRegisterService.blockMessage(messageKey);

        verify(networkServiceClient).post(eq(SERVICE_URI), requestCaptor.capture(), any(GenericType.class));
        assertEquals(messageKey, requestCaptor.getValue().getKey());
        assertEquals(DEFAULT_START_TIMEOUT, requestCaptor.getValue().getTtl());
    }

    /**
     * Test blockMessage with lowercase CREATED response
     */
    @Test
    public void blockMessage_CreatedResponseLowerCase_ReturnsTrue() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, "created");
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertTrue(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test blockMessage with mixed case CREATED response
     */
    @Test
    public void blockMessage_CreatedResponseMixedCase_ReturnsTrue() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, "CrEaTeD");
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertTrue(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test blockMessage when response has null value for response key
     */
    @Test
    public void blockMessage_NullResponseValue_ReturnsFalse() {
        Map<String, String> responseMap = new HashMap<>();
        responseMap.put(responseKey, null);
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertFalse(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test blockMessage when response has empty string for response key
     */
    @Test
    public void blockMessage_EmptyResponseValue_ReturnsFalse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, "");
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertFalse(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test blockMessage with DUPLICATE response
     */
    @Test
    public void blockMessage_DuplicateResponse_ReturnsFalse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, RegisterResponseEnum.DUPLICATE.name());
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertFalse(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test blockMessage with UPDATED response (wrong for block operation)
     */
    @Test
    public void blockMessage_UpdatedResponse_ReturnsFalse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, RegisterResponseEnum.UPDATED.name());
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertFalse(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test blockMessage with INCONSISTENT response
     */
    @Test
    public void blockMessage_InconsistentResponse_ReturnsFalse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, RegisterResponseEnum.INCONSISTENT.name());
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertFalse(messageRegisterService.blockMessage(messageKey));
    }

    // ===== Tests for blockMessage(String, int) - Custom Timeout =====

    /**
     * Test blockMessage with custom timeout - success
     */
    @Test
    public void blockMessage_WithCustomTimeout_Success_ReturnsTrue() {
        int customTimeout = 600; // 10 minutes
        Map<String, String> responseMap = ImmutableMap.of(responseKey, created);
        
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertTrue(messageRegisterService.blockMessage(messageKey, customTimeout));
    }

    /**
     * Test blockMessage with custom timeout passes correct parameters
     */
    @Test
    public void blockMessage_WithCustomTimeout_PassesCorrectParameters() {
        int customTimeout = 1800; // 30 minutes
        Map<String, String> responseMap = ImmutableMap.of(responseKey, created);
        ArgumentCaptor<RegisterRequest> requestCaptor = ArgumentCaptor.forClass(RegisterRequest.class);
        
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        messageRegisterService.blockMessage(messageKey, customTimeout);

        verify(networkServiceClient).post(eq(SERVICE_URI), requestCaptor.capture(), any(GenericType.class));
        assertEquals(messageKey, requestCaptor.getValue().getKey());
        assertEquals(customTimeout, requestCaptor.getValue().getTtl());
    }

    /**
     * Test blockMessage with custom timeout - null response
     */
    @Test
    public void blockMessage_WithCustomTimeout_NullResponse_ReturnsFalse() {
        int customTimeout = 600;
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(null);

        assertFalse(messageRegisterService.blockMessage(messageKey, customTimeout));
    }

    /**
     * Test blockMessage with custom timeout - empty response
     */
    @Test
    public void blockMessage_WithCustomTimeout_EmptyResponse_ReturnsFalse() {
        int customTimeout = 600;
        Map<String, String> emptyResponse = Collections.emptyMap();
        
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(emptyResponse);

        assertFalse(messageRegisterService.blockMessage(messageKey, customTimeout));
    }

    /**
     * Test blockMessage with custom timeout - duplicate response
     */
    @Test
    public void blockMessage_WithCustomTimeout_DuplicateResponse_ReturnsFalse() {
        int customTimeout = 600;
        Map<String, String> responseMap = ImmutableMap.of(responseKey, RegisterResponseEnum.DUPLICATE.name());
        
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertFalse(messageRegisterService.blockMessage(messageKey, customTimeout));
    }

    /**
     * Test blockMessage with zero timeout
     */
    @Test
    public void blockMessage_WithZeroTimeout_Success() {
        int zeroTimeout = 0;
        Map<String, String> responseMap = ImmutableMap.of(responseKey, created);
        ArgumentCaptor<RegisterRequest> requestCaptor = ArgumentCaptor.forClass(RegisterRequest.class);
        
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertTrue(messageRegisterService.blockMessage(messageKey, zeroTimeout));
        
        verify(networkServiceClient).post(eq(SERVICE_URI), requestCaptor.capture(), any(GenericType.class));
        assertEquals(zeroTimeout, requestCaptor.getValue().getTtl());
    }

    /**
     * Test blockMessage with negative timeout
     */
    @Test
    public void blockMessage_WithNegativeTimeout_Success() {
        int negativeTimeout = -100;
        Map<String, String> responseMap = ImmutableMap.of(responseKey, created);
        ArgumentCaptor<RegisterRequest> requestCaptor = ArgumentCaptor.forClass(RegisterRequest.class);
        
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertTrue(messageRegisterService.blockMessage(messageKey, negativeTimeout));
        
        verify(networkServiceClient).post(eq(SERVICE_URI), requestCaptor.capture(), any(GenericType.class));
        assertEquals(negativeTimeout, requestCaptor.getValue().getTtl());
    }

    /**
     * Test blockMessage with different custom timeouts
     */
    @Test
    public void blockMessage_WithDifferentCustomTimeouts() {
        int timeout1 = 120; // 2 minutes
        int timeout2 = 3600; // 1 hour
        
        Map<String, String> responseMap = ImmutableMap.of(responseKey, created);
        ArgumentCaptor<RegisterRequest> requestCaptor = ArgumentCaptor.forClass(RegisterRequest.class);
        
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        messageRegisterService.blockMessage(messageKey, timeout1);
        messageRegisterService.blockMessage(messageKey, timeout2);

        verify(networkServiceClient, times(2)).post(eq(SERVICE_URI), requestCaptor.capture(), any(GenericType.class));
        
        assertEquals(timeout1, requestCaptor.getAllValues().get(0).getTtl());
        assertEquals(timeout2, requestCaptor.getAllValues().get(1).getTtl());
    }

    // ===== Additional Tests for releaseMessage =====

    /**
     * Test that releaseMessage passes correct default end timeout parameter
     */
    @Test
    public void releaseMessage_PassesCorrectDefaultTimeout() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, updated);
        ArgumentCaptor<RegisterRequest> requestCaptor = ArgumentCaptor.forClass(RegisterRequest.class);
        
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        messageRegisterService.releaseMessage(messageKey);

        verify(networkServiceClient).put(eq(SERVICE_URI), requestCaptor.capture(), any(GenericType.class));
        assertEquals(messageKey, requestCaptor.getValue().getKey());
        assertEquals(DEFAULT_END_TIMEOUT, requestCaptor.getValue().getTtl());
    }

    /**
     * Test releaseMessage with lowercase UPDATED response
     */
    @Test
    public void releaseMessage_UpdatedResponseLowerCase_ReturnsTrue() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, "updated");
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertTrue(messageRegisterService.releaseMessage(messageKey));
    }

    /**
     * Test releaseMessage with mixed case UPDATED response
     */
    @Test
    public void releaseMessage_UpdatedResponseMixedCase_ReturnsTrue() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, "UpDaTeD");
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertTrue(messageRegisterService.releaseMessage(messageKey));
    }

    /**
     * Test releaseMessage with lowercase INCONSISTENT response
     */
    @Test
    public void releaseMessage_InconsistentResponseLowerCase_ReturnsTrue() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, "inconsistent");
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertTrue(messageRegisterService.releaseMessage(messageKey));
    }

    /**
     * Test releaseMessage with mixed case INCONSISTENT response
     */
    @Test
    public void releaseMessage_InconsistentResponseMixedCase_ReturnsTrue() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, "InCoNsIsTeNt");
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertTrue(messageRegisterService.releaseMessage(messageKey));
    }

    /**
     * Test releaseMessage when response has empty map
     */
    @Test
    public void releaseMessage_EmptyResponse_ReturnsFalse() {
        Map<String, String> emptyResponse = Collections.emptyMap();
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(emptyResponse);

        assertFalse(messageRegisterService.releaseMessage(messageKey));
    }

    /**
     * Test releaseMessage when response has null value for response key
     */
    @Test
    public void releaseMessage_NullResponseValue_ReturnsFalse() {
        Map<String, String> responseMap = new HashMap<>();
        responseMap.put(responseKey, null);
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertFalse(messageRegisterService.releaseMessage(messageKey));
    }

    /**
     * Test releaseMessage when response has empty string for response key
     */
    @Test
    public void releaseMessage_EmptyResponseValue_ReturnsFalse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, "");
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertFalse(messageRegisterService.releaseMessage(messageKey));
    }

    /**
     * Test releaseMessage with CREATED response (wrong for release operation)
     */
    @Test
    public void releaseMessage_CreatedResponse_ReturnsFalse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, RegisterResponseEnum.CREATED.name());
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertFalse(messageRegisterService.releaseMessage(messageKey));
    }

    /**
     * Test releaseMessage with DUPLICATE response
     */
    @Test
    public void releaseMessage_DuplicateResponse_ReturnsFalse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, RegisterResponseEnum.DUPLICATE.name());
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertFalse(messageRegisterService.releaseMessage(messageKey));
    }

    /**
     * Test releaseMessage with RETRY response
     */
    @Test
    public void releaseMessage_RetryResponse_ReturnsFalse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, RegisterResponseEnum.RETRY.name());
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertFalse(messageRegisterService.releaseMessage(messageKey));
    }

    /**
     * Test releaseMessage with invalid response
     */
    @Test
    public void releaseMessage_InvalidResponse_ReturnsFalse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, "INVALID_STATUS");
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        assertFalse(messageRegisterService.releaseMessage(messageKey));
    }

    // ===== Exception Handling Tests =====

    /**
     * Test blockMessage throws exception when network error occurs
     */
    @Test(expected = RuntimeException.class)
    public void blockMessage_NetworkException_ThrowsException() {
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenThrow(new RuntimeException("Network error"));

        messageRegisterService.blockMessage(messageKey);
    }

    /**
     * Test blockMessage with custom timeout throws exception when network error occurs
     */
    @Test(expected = RuntimeException.class)
    public void blockMessage_WithCustomTimeout_NetworkException_ThrowsException() {
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenThrow(new RuntimeException("Network error"));

        messageRegisterService.blockMessage(messageKey, 600);
    }

    /**
     * Test releaseMessage throws exception when network error occurs
     */
    @Test(expected = RuntimeException.class)
    public void releaseMessage_NetworkException_ThrowsException() {
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenThrow(new RuntimeException("Network error"));

        messageRegisterService.releaseMessage(messageKey);
    }

    // ===== Integration Scenario Tests =====

    /**
     * Test complete block and release scenario
     */
    @Test
    public void blockAndRelease_Scenario_Success() {
        Map<String, String> blockResponse = ImmutableMap.of(responseKey, created);
        Map<String, String> releaseResponse = ImmutableMap.of(responseKey, updated);
        
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(blockResponse);
        
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(releaseResponse);

        boolean blockResult = messageRegisterService.blockMessage(messageKey);
        boolean releaseResult = messageRegisterService.releaseMessage(messageKey);

        assertTrue(blockResult);
        assertTrue(releaseResult);
        verify(networkServiceClient).post(eq(SERVICE_URI), any(RegisterRequest.class), any(GenericType.class));
        verify(networkServiceClient).put(eq(SERVICE_URI), any(RegisterRequest.class), any(GenericType.class));
    }

    /**
     * Test block with custom timeout then release scenario
     */
    @Test
    public void blockWithCustomTimeout_ThenRelease_Scenario() {
        int customTimeout = 1200;
        Map<String, String> blockResponse = ImmutableMap.of(responseKey, created);
        Map<String, String> releaseResponse = ImmutableMap.of(responseKey, inconsistent);
        
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(blockResponse);
        
        when(networkServiceClient.put(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(releaseResponse);

        boolean blockResult = messageRegisterService.blockMessage(messageKey, customTimeout);
        boolean releaseResult = messageRegisterService.releaseMessage(messageKey);

        assertTrue(blockResult);
        assertTrue(releaseResult);
    }

    /**
     * Test multiple different message keys
     */
    @Test
    public void blockMessage_WithDifferentMessageKeys() {
        String key1 = "SCAC-CODE-1";
        String key2 = "SCAC-CODE-2";
        
        Map<String, String> responseMap = ImmutableMap.of(responseKey, created);
        ArgumentCaptor<RegisterRequest> requestCaptor = ArgumentCaptor.forClass(RegisterRequest.class);
        
        when(networkServiceClient.post(anyString(), any(RegisterRequest.class), any(GenericType.class)))
                .thenReturn(responseMap);

        messageRegisterService.blockMessage(key1);
        messageRegisterService.blockMessage(key2);

        verify(networkServiceClient, times(2)).post(eq(SERVICE_URI), requestCaptor.capture(), any(GenericType.class));
        
        assertEquals(key1, requestCaptor.getAllValues().get(0).getKey());
        assertEquals(key2, requestCaptor.getAllValues().get(1).getKey());
    }

    /**
     * Test constructor initializes correctly
     */
    @Test
    public void testConstructor_InitializesCorrectly() {
        ServiceDefinition definition = new ServiceDefinition();
        definition.setUri("https://test.com");
        
        MessageRegisterService service = new MessageRegisterService(definition, networkServiceClient);
        
        assertNotNull(service);
    }
}
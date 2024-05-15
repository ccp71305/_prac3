package com.inttra.mercury.oceanschedules.process.common.networkservices.messageRegister;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.messageRegister.model.RegisterRequest;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.core.GenericType;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MessageRegisterServiceTest {
    private static final String messageKey = "key";
    private static final String responseKey = "response";
    private static final String created = "CREATED";
    private static final String retry = "RETRY";
    private static final String updated = "UPDATED";
    private static final String inconsistent = "INCONSISTENT";
    private static final String other = "OTHER";

    @Mocked
    private NetworkServiceClient networkServiceClient;

    @Mocked
    private ServiceDefinition messageRegisterDefinition;

    private MessageRegisterService messageRegisterService;

    @Before
    public void setUp() throws Exception {
        messageRegisterService = new MessageRegisterService(messageRegisterDefinition, networkServiceClient);
    }

    /**
     * Test condition when CREATED is given in response
     */
    @Test
    public void blockMessageCreatedResponse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, created);
        new Expectations() {{
            networkServiceClient.post(anyString, (RegisterRequest)any, new GenericType<Map<String, String>>(){});
            result = responseMap;
        }};

        assertTrue(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test condition when RETRY is given in response
     */
    @Test
    public void blockMessageRetryResponse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, retry);
        new Expectations() {{
            networkServiceClient.post(anyString, (RegisterRequest)any, new GenericType<Map<String, String>>(){});
            result = responseMap;
        }};

        assertFalse(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test condition when NULL response
     */
    @Test
    public void blockMessageNullResponse() {
        Map<String, String> responseMap = null;
        new Expectations() {{
            networkServiceClient.post(anyString, (RegisterRequest)any, new GenericType<Map<String, String>>(){});
            result = responseMap;
        }};

        assertFalse(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test condition when EMPTY response
     */
    @Test
    public void blockMessageEmptyResponse() {
        Map<String, String> responseMap = new HashMap<>();
        new Expectations() {{
            networkServiceClient.post(anyString, (RegisterRequest)any, new GenericType<Map<String, String>>(){});
            result = responseMap;
        }};

        assertFalse(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test condition when unknown response
     */
    @Test
    public void blockMessageUnknownResponse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, other);
        new Expectations() {{
            networkServiceClient.post(anyString, (RegisterRequest)any, new GenericType<Map<String, String>>(){});
            result = responseMap;
        }};

        assertFalse(messageRegisterService.blockMessage(messageKey));
    }

    /**
     * Test condition when messages is released from it's block
     */
    @Test
    public void releaseMessageValidResponse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, updated);
        new Expectations() {{
            networkServiceClient.put(anyString, (RegisterRequest)any, new GenericType<Map<String, String>>(){});
            result = responseMap;
        }};

        assertTrue(messageRegisterService.releaseMessage(messageKey));
    }

    /**
     * Test condition when messages is released from it's block
     */
    @Test
    public void releaseMessageWithInconsistentResponse() {
        Map<String, String> responseMap = ImmutableMap.of(responseKey, inconsistent);
        new Expectations() {{
            networkServiceClient.put(anyString, (RegisterRequest)any, new GenericType<Map<String, String>>(){});
            result = responseMap;
        }};

        assertTrue(messageRegisterService.releaseMessage(messageKey));
    }

    /**
     * Test condition when result is null
     */
    @Test
    public void releaseMessageWithNullResponse() {
        Map<String, String> responseMap = null;
        new Expectations() {{
            networkServiceClient.put(anyString, (RegisterRequest)any, new GenericType<Map<String, String>>(){});
            result = responseMap;
        }};

        assertFalse(messageRegisterService.releaseMessage(messageKey));
    }
}
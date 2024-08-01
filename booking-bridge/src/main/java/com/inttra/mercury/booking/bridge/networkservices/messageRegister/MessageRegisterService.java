package com.inttra.mercury.booking.bridge.networkservices.messageRegister;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.bridge.common.event.EventGenerator;
import com.inttra.mercury.booking.bridge.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.bridge.networkservices.messageRegister.model.RegisterRequest;
import com.inttra.mercury.booking.bridge.networkservices.messageRegister.model.RegisterResponseEnum;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * Use MessageRegister API as a locking mechanism for Processing
 * This will prevent same xlogs to be sent multiple times.
 */
@Slf4j
public class MessageRegisterService {
    private static final String MESSAGE_REGISTER_KEY = "message-register";
    private static final String RESPONSE_KEY = "response";
    private static final int DEFAULT_START_TIMEOUT = 5 * 60; // 5 minutes
    private static final int DEFAULT_END_TIMEOUT = 1; // 1 second

    private final NetworkServiceClient networkServiceClient;
    private final ServiceDefinition messageRegisterDefinition;

    @Inject
    public MessageRegisterService(@Named(MESSAGE_REGISTER_KEY) final ServiceDefinition messageRegisterDefinition,
                                final NetworkServiceClient networkServiceClient) {
        this.networkServiceClient = networkServiceClient;
        this.messageRegisterDefinition = messageRegisterDefinition;
    }

    /**
     * Attempt to add a messageKey to Message Registry.
     * If the messageKey can be added, that means no other process is using that messageKey
     * The process can continue doing it's work for that message
     * If the messageKey cannot be added, then another process is already doing work
     * for that messageKey. No work should be performed.
     * The messageKey will be blocked for 45 minutes, if not released sooner.
     * @param messageKey - An identifier for a message within a process
     * @return True - The message is not being used by another process. Work can continue.
     * False - The message is being used by another process. Stop work.
     */
    public boolean lockMessage(String messageKey,Map<String, String> tokens) {
        RegisterRequest registerRequest = new RegisterRequest(messageKey, DEFAULT_START_TIMEOUT);
        Map<String, String> result = networkServiceClient.post(messageRegisterDefinition.getUri(), registerRequest, new GenericType<>(){});
        log.info("Message Register Response for key {} is {}",messageKey, result);
        if(result != null) {
           result.keySet().stream().filter(resp->resp.equals("response"))
                   .findFirst().ifPresent(resp-> tokens.put(EventGenerator.TOKEN_LOCK_STATE,result.get("response")));
        }
        return !(result == null ||
                result.isEmpty() ||
                Strings.isNullOrEmpty(result.get(RESPONSE_KEY)) ||
                !RegisterResponseEnum.CREATED.name().equalsIgnoreCase(result.get(RESPONSE_KEY)));
    }

    /**
     * Release a lock for the given messageKey
     * @param messageKey - An identifier for a message within a process
     * @return True - lock was released for this message
     * False - Unable to release lock.
     */
    public boolean releaseLock(String messageKey) {
        RegisterRequest registerRequest = new RegisterRequest(messageKey, DEFAULT_END_TIMEOUT);
        Map<String, String> result = networkServiceClient.put(messageRegisterDefinition.getUri(), registerRequest, new GenericType<Map<String, String>>(){});
        log.info("Message Register Response for key {} is {}", messageKey,result);
        return !(result == null ||
                result.isEmpty() ||
                Strings.isNullOrEmpty(result.get(RESPONSE_KEY)) ||
                !(RegisterResponseEnum.UPDATED.name().equalsIgnoreCase(result.get(RESPONSE_KEY)) ||
                        RegisterResponseEnum.INCONSISTENT.name().equalsIgnoreCase(result.get(RESPONSE_KEY))));

    }

}

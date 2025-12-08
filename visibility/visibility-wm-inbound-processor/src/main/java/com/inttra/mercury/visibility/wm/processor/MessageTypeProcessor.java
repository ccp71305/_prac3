package com.inttra.mercury.visibility.wm.processor;

import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.wm.model.WatermillMessageType;

import java.util.Map;

/**
 * Interface for processing different message types from Watermill
 */
public interface MessageTypeProcessor {

    /**
     * Transform and process the payload for specific message type
     *
     * @param payload The message payload
     * @param metaData The metadata associated with the message
     * @return Map of tokens for logging purposes
     * @throws Exception if processing fails
     */
    Map<String, String> transformAndProcess(String payload, MetaData metaData) throws Exception;

    /**
     * Returns the message type that this processor handles
     *
     * @return The WatermillMessageType
     */
    WatermillMessageType getMessageType();
}


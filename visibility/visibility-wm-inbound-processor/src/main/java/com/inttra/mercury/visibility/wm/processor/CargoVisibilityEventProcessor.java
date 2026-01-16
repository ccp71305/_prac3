package com.inttra.mercury.visibility.wm.processor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.wm.model.WatermillMessageType;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class CargoVisibilityEventProcessor implements MessageTypeProcessor {

    private final ObjectMapper objectMapper;

    @Inject
    public CargoVisibilityEventProcessor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Map<String, String> transformAndProcess(String payload, MetaData metaData) throws Exception {
        log.info("Processing CargoVisibilityEvent message");
        Map<String, String> tokens = new HashMap<>();
        log.warn("CargoVisibilityEvent processing not yet implemented");
        tokens.put("messageType", WatermillMessageType.CARGO_VISIBILITY_EVENT.getDescription());
        return tokens;
    }

    @Override
    public WatermillMessageType getMessageType() {
        return WatermillMessageType.CARGO_VISIBILITY_EVENT;
    }
}


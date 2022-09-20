package com.inttra.mercury.visibility.inbound.processor.customTransformer;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Map;

@Singleton
@Slf4j
public class WHLCStatusTransformer implements InboundTransformer {
    private static final String RESOURCE_FILE_NAME = "transformer/whlc_status_event_map.json";
    private final Map<String, String> statusEventMap;

    @Inject
    public WHLCStatusTransformer() {
        statusEventMap = getMapFromResource();
    }

    private Map<String, String> getMapFromResource() {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(RESOURCE_FILE_NAME)) {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(inputStream, new TypeReference<Map<String, String>>() {});
        } catch (IOException e) {
            log.error("Could not load status event map {}", RESOURCE_FILE_NAME, e);
        }
        return Collections.emptyMap();
    }

    @Override
    public EdiContainerEvent customize(EdiContainerEvent ediContainerEvent) {
        if (ediContainerEvent != null &&
                StringUtils.isNotBlank(ediContainerEvent.getEventCode())) {
            String originalCode = ediContainerEvent.getEventCode();
            ediContainerEvent.setEventCode(statusEventMap.getOrDefault(originalCode, originalCode));
        }
        return ediContainerEvent;
    }
}


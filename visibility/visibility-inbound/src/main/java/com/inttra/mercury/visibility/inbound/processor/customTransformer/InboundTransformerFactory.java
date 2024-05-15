package com.inttra.mercury.visibility.inbound.processor.customTransformer;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.inject.Inject;
import java.util.Map;

/**
 * Returns appropriate Inbound Transformer
 */
@Slf4j
public class InboundTransformerFactory {
    private final Map<String, InboundTransformer> transformers;

    @Inject
    public InboundTransformerFactory(Map<String, InboundTransformer> transformers) {
        this.transformers = transformers;
    }

    public InboundTransformer getTransformer(String transformerName) {
        if (StringUtils.isBlank(transformerName)) {
            throw new IllegalArgumentException("Transformer name must be provided");
        }
        InboundTransformer inboundTransformer = transformers.get(transformerName);
        if (inboundTransformer == null) {
            throw new IllegalArgumentException(String.format("Invalid transformer name - '%s'", transformerName));
        }
        return inboundTransformer;
    }
}

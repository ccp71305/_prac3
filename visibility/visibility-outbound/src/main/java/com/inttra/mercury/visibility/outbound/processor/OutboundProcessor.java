package com.inttra.mercury.visibility.outbound.processor;

import com.google.inject.Inject;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

//TODO: Complete implementation of outbound processor
@Slf4j
public class OutboundProcessor implements StatusEventProcessor<LocalDateTime> {
    private final OutboundProcessorConfig config;

    @Inject
    public OutboundProcessor(OutboundProcessorConfig config) {
        this.config = config;
    }

    @Override
    public void start()  {
    }

    @Override
    public void stop()  {
    }

    @Override
    public boolean isEnabled() {
        return config.isEnabled();
    }

    @Override
    public void process(LocalDateTime executionStart) throws ProcessingException {
    }

}

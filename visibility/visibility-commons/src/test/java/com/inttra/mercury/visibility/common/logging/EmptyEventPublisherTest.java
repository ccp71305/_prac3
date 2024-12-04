package com.inttra.mercury.visibility.common.logging;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class EmptyEventPublisherTest {

    @Mock
    private Logger log;

    @InjectMocks
    private EmptyEventPublisher eventPublisher;

    @Test
    void publishEvent() {
        eventPublisher.publishEvent(Collections.emptyList());
       // verify(log).debug(any());
    }
}
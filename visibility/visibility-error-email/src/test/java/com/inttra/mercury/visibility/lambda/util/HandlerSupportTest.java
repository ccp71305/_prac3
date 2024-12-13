package com.inttra.mercury.visibility.lambda.util;

import com.amazonaws.SdkClientException;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class HandlerSupportTest {

    @Test
    void loadConfig() {
        assertThrows(ProcessingException.class, ()->HandlerSupport.loadConfig("dev"));
        assertNotNull(HandlerSupport.loadConfig("int"));
    }

    @Test
    @Disabled
    void createInjector() {
        assertThrows(RuntimeException.class, () -> HandlerSupport.createInjector("int"));
    }
}
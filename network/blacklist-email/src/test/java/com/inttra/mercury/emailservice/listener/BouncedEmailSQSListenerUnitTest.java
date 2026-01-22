package com.inttra.mercury.emailservice.listener;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

public class BouncedEmailSQSListenerUnitTest {

    private BouncedEmailSQSListener uut;

    @BeforeEach
    void setUp() {
        uut = new BouncedEmailSQSListener();
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void constructor_createsInstance() {
        assertDoesNotThrow(() -> {
            var listener = new BouncedEmailSQSListener();
            assertNotNull(listener);
        });
    }
}

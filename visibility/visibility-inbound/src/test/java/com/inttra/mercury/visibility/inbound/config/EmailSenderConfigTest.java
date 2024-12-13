package com.inttra.mercury.visibility.inbound.config;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmailSenderConfigTest {

    @Test
    public void testGetterSetter(){
        EmailSenderConfig config = new EmailSenderConfig();
        config.setInternalEmails(List.of("test@e2open.com"));
        config.setSourceEmail("no-reply@e2open.com");
        assertEquals(config.getInternalEmails(), List.of("test@e2open.com"));
        assertEquals(config.getSourceEmail(), "no-reply@e2open.com");
    }
}
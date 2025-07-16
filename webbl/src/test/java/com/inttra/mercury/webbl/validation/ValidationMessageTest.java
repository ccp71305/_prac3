package com.inttra.mercury.webbl.validation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ValidationMessageTest {

    @Test
    void testNoArgsConstructorAndSetters() {
        ValidationMessage msg = new ValidationMessage();
        msg.setMessageType("ERROR");
        msg.setMessageCode("E001");
        msg.setMessage("Invalid input");

        assertThat(msg.getMessageType()).isEqualTo("ERROR");
        assertThat(msg.getMessageCode()).isEqualTo("E001");
        assertThat(msg.getMessage()).isEqualTo("Invalid input");
    }

    @Test
    void testAllArgsConstructor() {
        ValidationMessage msg = new ValidationMessage("WARN", "W001", "Check value");
        assertThat(msg.getMessageType()).isEqualTo("WARN");
        assertThat(msg.getMessageCode()).isEqualTo("W001");
        assertThat(msg.getMessage()).isEqualTo("Check value");
    }

    @Test
    void testBuilder() {
        ValidationMessage msg = ValidationMessage.builder()
                .messageType("INFO")
                .messageCode("I001")
                .message("All good")
                .build();

        assertThat(msg.getMessageType()).isEqualTo("INFO");
        assertThat(msg.getMessageCode()).isEqualTo("I001");
        assertThat(msg.getMessage()).isEqualTo("All good");
    }

    @Test
    void testEqualsAndHashCode() {
        ValidationMessage msg1 = new ValidationMessage("ERROR", "E002", "Something went wrong");
        ValidationMessage msg2 = new ValidationMessage("ERROR", "E002", "Something went wrong");

        assertThat(msg1).isEqualTo(msg2);
        assertThat(msg1.hashCode()).isEqualTo(msg2.hashCode());
    }

    @Test
    void testToString() {
        ValidationMessage msg = new ValidationMessage("INFO", "I002", "Test message");
        String str = msg.toString();
        assertThat(str).contains("INFO");
        assertThat(str).contains("I002");
        assertThat(str).contains("Test message");
    }
}
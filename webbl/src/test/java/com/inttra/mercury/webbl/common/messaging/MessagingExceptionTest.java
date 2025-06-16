package com.inttra.mercury.webbl.common.messaging;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MessagingExceptionTest {

    @Test
    void defaultConstructor_shouldCreateException() {
        MessagingException ex = new MessagingException();
        assertThat(ex).isInstanceOf(MessagingException.class);
        assertThat(ex.getMessage()).isNull();
        assertThat(ex.getCause()).isNull();
    }

    @Test
    void messageConstructor_shouldSetMessage() {
        MessagingException ex = new MessagingException("error");
        assertThat(ex.getMessage()).isEqualTo("error");
        assertThat(ex.getCause()).isNull();
    }

    @Test
    void messageAndCauseConstructor_shouldSetMessageAndCause() {
        Throwable cause = new RuntimeException("cause");
        MessagingException ex = new MessagingException("error", cause);
        assertThat(ex.getMessage()).isEqualTo("error");
        assertThat(ex.getCause()).isSameAs(cause);
    }

    @Test
    void causeConstructor_shouldSetCause() {
        Throwable cause = new RuntimeException("cause");
        MessagingException ex = new MessagingException(cause);
        assertThat(ex.getCause()).isSameAs(cause);
    }

    @Test
    void fullConstructor_shouldSetAllFields() {
        Throwable cause = new RuntimeException("cause");
        MessagingException ex = new MessagingException("error", cause, true, false);
        assertThat(ex.getMessage()).isEqualTo("error");
        assertThat(ex.getCause()).isSameAs(cause);
        assertThat(ex.getSuppressed()).isEmpty();
        assertThat(ex.getStackTrace()).isEmpty();
    }
}
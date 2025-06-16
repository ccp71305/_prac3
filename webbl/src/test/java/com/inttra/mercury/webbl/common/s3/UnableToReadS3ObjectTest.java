package com.inttra.mercury.webbl.common.s3;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UnableToReadS3ObjectTest {

    @Test
    public void testConstructor() {
        UnableToReadS3Object exception = new UnableToReadS3Object("test message", new Throwable("cause"));
        assertThat(exception.getMessage()).isEqualTo("test message");
        assertThat(exception.getCause()).isNotNull().hasMessage("cause");
    }
}
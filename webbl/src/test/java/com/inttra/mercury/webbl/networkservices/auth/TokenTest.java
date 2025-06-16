package com.inttra.mercury.webbl.networkservices.auth;

import org.junit.jupiter.api.Test;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class TokenTest {

    @Test
    void isValid_returnsTrue_forFixedTimeout_andNotExpired() {
        Date generated = Date.from(ZonedDateTime.now(ZoneOffset.UTC).minusSeconds(10).toInstant());
        Token token = Token.builder()
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenGeneratedUtc(generated)
                .tokenTtl(60)
                .build();

        assertThat(token.isValid()).isTrue();
    }

    @Test
    void isValid_returnsFalse_forFixedTimeout_andExpired() {
        Date generated = Date.from(ZonedDateTime.now(ZoneOffset.UTC).minusSeconds(120).toInstant());
        Token token = Token.builder()
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenGeneratedUtc(generated)
                .tokenTtl(60)
                .build();

        assertThat(token.isValid()).isFalse();
    }

    @Test
    void isValid_returnsTrue_forInactivityTimeout_andNotExpired() {
        Date lastAccess = Date.from(ZonedDateTime.now(ZoneOffset.UTC).minusSeconds(10).toInstant());
        Token token = Token.builder()
                .tokenExpiryType(Token.INACTIVITY_TIMEOUT)
                .tokenLastAccessUtc(lastAccess)
                .tokenTtl(60)
                .build();

        assertThat(token.isValid()).isTrue();
    }

    @Test
    void isValid_returnsFalse_forInactivityTimeout_andExpired() {
        Date lastAccess = Date.from(ZonedDateTime.now(ZoneOffset.UTC).minusSeconds(120).toInstant());
        Token token = Token.builder()
                .tokenExpiryType(Token.INACTIVITY_TIMEOUT)
                .tokenLastAccessUtc(lastAccess)
                .tokenTtl(60)
                .build();

        assertThat(token.isValid()).isFalse();
    }

    @Test
    void isValid_returnsFalse_whenTokenDateIsNull() {
        Token token = Token.builder()
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenGeneratedUtc(null)
                .tokenTtl(60)
                .build();

        assertThat(token.isValid()).isFalse();
    }

    @Test
    void isValid_returnsFalse_whenTokenExpiryTypeIsUnknown() {
        Token token = Token.builder()
                .tokenExpiryType("UNKNOWN")
                .tokenTtl(60)
                .build();

        assertThat(token.isValid()).isFalse();
    }
}
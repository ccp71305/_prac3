package com.inttra.mercury.cargo.visibility.networkservices.auth;

import org.junit.jupiter.api.Test;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TokenTest {
    @Test
    void isValid_returnsFalse_whenTokenExpiryTypeIsNull() {
        Token token = Token.builder()
                .tokenExpiryType(null)
                .tokenTtl(60)
                .tokenGeneratedUtc(null)
                .tokenLastAccessUtc(null)
                .build();
        assertFalse(token.isValid());
    }

    @Test
    void isValid_returnsFalse_whenTokenDateIsNull() {
        Token token = Token.builder()
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(60)
                .tokenGeneratedUtc(null)
                .build();
        assertFalse(token.isValid());
    }

    @Test
    void isValid_returnsFalse_whenTokenIsExpired() {
        Date generated = Date.from(ZonedDateTime.now(ZoneOffset.UTC).minusMinutes(10).toInstant());
        Token token = Token.builder()
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(60)
                .tokenGeneratedUtc(generated)
                .build();
        assertFalse(token.isValid());
    }

    @Test
    void isValid_returnsTrue_whenTokenIsNotExpired_fixedTimeout() {
        Date generated = Date.from(ZonedDateTime.now(ZoneOffset.UTC).minusSeconds(10).toInstant());
        Token token = Token.builder()
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(60)
                .tokenGeneratedUtc(generated)
                .build();
        assertTrue(token.isValid());
    }

    @Test
    void isValid_returnsTrue_whenTokenIsNotExpired_inactivityTimeout() {
        Date lastAccess = Date.from(ZonedDateTime.now(ZoneOffset.UTC).minusSeconds(10).toInstant());
        Token token = Token.builder()
                .tokenExpiryType(Token.INACTIVITY_TIMEOUT)
                .tokenTtl(60)
                .tokenLastAccessUtc(lastAccess)
                .build();
        assertTrue(token.isValid());
    }

    @Test
    void isValid_returnsFalse_whenTokenIsExpired_inactivityTimeout() {
        Date lastAccess = Date.from(ZonedDateTime.now(ZoneOffset.UTC).minusMinutes(10).toInstant());
        Token token = Token.builder()
                .tokenExpiryType(Token.INACTIVITY_TIMEOUT)
                .tokenTtl(60)
                .tokenLastAccessUtc(lastAccess)
                .build();
        assertFalse(token.isValid());
    }

    @Test
    void addSeconds_addsCorrectly() {
        Date now = new Date();
        ZonedDateTime zdt = ZonedDateTime.ofInstant(now.toInstant(), ZoneOffset.UTC);
        ZonedDateTime result = invokeAddSeconds(now);
        assertEquals(zdt.plusSeconds(120).truncatedTo(java.time.temporal.ChronoUnit.SECONDS),
                result.truncatedTo(java.time.temporal.ChronoUnit.SECONDS));
    }

    // Helper to access private static method
    private ZonedDateTime invokeAddSeconds(Date date) {
        try {
            java.lang.reflect.Method m = Token.class.getDeclaredMethod("addSeconds", Date.class, Integer.class);
            m.setAccessible(true);
            return (ZonedDateTime) m.invoke(null, date, 120);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}


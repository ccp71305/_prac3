package com.inttra.mercury.oceanschedules.collector.client.external.msc.auth;

import com.inttra.mercury.oceanschedules.collector.client.external.msc.auth.model.MscToken;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for MSC Authentication components.
 * 
 * Note: Tests for MscAuthClient.getToken() are limited because:
 * 1. JWT creation requires a valid RSA private key which should not be included in tests
 * 2. The createJWT() method is private and cannot be mocked
 * 3. Integration testing with actual credentials should be done in separate integration test suite
 * 
 * These tests focus on:
 * - MscToken behavior and validation
 * - Constants and configuration
 */
class MscAuthClientTest {

    @Test
    void testMscAuthClient_ServiceConfigName() {
        assertEquals("msc", MscAuthClient.SERVICE_CONFIG_NAME);
    }

    @Test
    void testMscToken_IsInvalid_WhenExpired() {
        MscToken expiredToken = new MscToken();
        expiredToken.setExpires_in(-1); // Already expired

        assertTrue(expiredToken.isInValid());
    }

    @Test
    void testMscToken_IsValid_WhenNotExpired() {
        MscToken validToken = new MscToken();
        validToken.setExpires_in(3600); // Expires in 1 hour

        assertFalse(validToken.isInValid());
        assertTrue(validToken.getExpirationDateTime().isAfter(Instant.now()));
    }

    @Test
    void testMscToken_ExpirationDateTime_IsSetCorrectly() {
        MscToken token = new MscToken();
        token.setExpires_in(60); // Expires in 60 seconds

        Instant expiration = token.getExpirationDateTime();
        
        assertNotNull(expiration);
        assertTrue(expiration.isAfter(Instant.now()));
        assertTrue(expiration.isBefore(Instant.now().plusSeconds(61)));
    }

    @Test
    void testMscToken_TokenType_SetAndGet() {
        MscToken token = new MscToken();
        token.setToken_type("Bearer");

        assertEquals("Bearer", token.getToken_type());
    }

    @Test
    void testMscToken_AccessToken_SetAndGet() {
        MscToken token = new MscToken();
        token.setAccess_token("test-access-token-12345");

        assertEquals("test-access-token-12345", token.getAccess_token());
    }

    @Test
    void testMscToken_ExtExpiresIn_SetAndGet() {
        MscToken token = new MscToken();
        token.setExt_expires_in(7200);

        assertEquals(7200, token.getExt_expires_in());
    }

    @Test
    void testMscToken_ExpirationDateTime_WithZeroExpiry() {
        MscToken token = new MscToken();
        token.setExpires_in(0); // Expires immediately

        // The token should be considered invalid or very close to current time
        Instant expiration = token.getExpirationDateTime();
        assertNotNull(expiration);
        
        // Should be very close to now (within 1 second tolerance)
        long secondsDiff = Math.abs(expiration.getEpochSecond() - Instant.now().getEpochSecond());
        assertTrue(secondsDiff <= 1);
    }

    @Test
    void testMscToken_ExpirationDateTime_UpdatedOnSetExpiry() {
        MscToken token = new MscToken();
        
        token.setExpires_in(60);
        Instant firstExpiration = token.getExpirationDateTime();
        
        // Wait a bit and set again
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        token.setExpires_in(120);
        Instant secondExpiration = token.getExpirationDateTime();
        
        // Second expiration should be later than first
        assertTrue(secondExpiration.isAfter(firstExpiration));
    }
}

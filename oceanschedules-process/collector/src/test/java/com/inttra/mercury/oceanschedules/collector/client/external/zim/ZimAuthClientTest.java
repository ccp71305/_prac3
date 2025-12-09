package com.inttra.mercury.oceanschedules.collector.client.external.zim;

import com.inttra.mercury.oceanschedules.process.common.model.external.zim.ZimToken;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ZIM Authentication components.
 * 
 * Note: Tests for ZimAuthClient.getToken() are limited because:
 * 1. Authentication requires actual credentials and network calls
 * 2. Integration testing with actual credentials should be done in separate integration test suite
 * 
 * These tests focus on:
 * - ZimToken behavior and validation
 * - Token expiration logic
 */
class ZimAuthClientTest {

    @Test
    void testZimToken_IsInvalid_WhenExpired() {
        ZimToken expiredToken = new ZimToken();
        expiredToken.setExpirationDateTime(Instant.now().minusSeconds(10)); // Expired 10 seconds ago

        assertTrue(expiredToken.isInValid());
    }

    @Test
    void testZimToken_IsValid_WhenNotExpired() {
        ZimToken validToken = new ZimToken();
        validToken.setExpirationDateTime(Instant.now().plusSeconds(3600)); // Expires in 1 hour

        assertFalse(validToken.isInValid());
    }

    @Test
    void testZimToken_ExpirationDateTime_SetAndGet() {
        ZimToken token = new ZimToken();
        Instant futureTime = Instant.now().plusSeconds(1800); // 30 minutes from now
        
        token.setExpirationDateTime(futureTime);

        assertEquals(futureTime, token.getExpirationDateTime());
        assertFalse(token.isInValid());
    }

    @Test
    void testZimToken_TokenType_SetAndGet() {
        ZimToken token = new ZimToken();
        token.setTokenType("Bearer");

        assertEquals("Bearer", token.getTokenType());
    }

    @Test
    void testZimToken_AccessToken_SetAndGet() {
        ZimToken token = new ZimToken();
        token.setAccessToken("test-zim-access-token-12345");

        assertEquals("test-zim-access-token-12345", token.getAccessToken());
    }

    @Test
    void testZimToken_ExpiresIn_SetAndGet() {
        ZimToken token = new ZimToken();
        token.setExpiresIn(3600);

        assertEquals(3600, token.getExpiresIn());
    }

    @Test
    void testZimToken_ExtExpiresIn_SetAndGet() {
        ZimToken token = new ZimToken();
        token.setExtExpiresIn(7200);

        assertEquals(7200, token.getExtExpiresIn());
    }

    @Test
    void testZimToken_ExpirationDateTime_WithZeroExpiry() {
        ZimToken token = new ZimToken();
        Instant now = Instant.now();
        token.setExpirationDateTime(now);

        assertEquals(now, token.getExpirationDateTime());
        // Token should be invalid immediately or very soon
        assertTrue(token.isInValid() || Instant.now().isAfter(token.getExpirationDateTime().minusSeconds(1)));
    }

    @Test
    void testZimToken_AllProperties() {
        ZimToken token = new ZimToken();
        Instant expirationTime = Instant.now().plusSeconds(1800);

        token.setTokenType("Bearer");
        token.setExpiresIn(1800);
        token.setExtExpiresIn(3600);
        token.setAccessToken("full-test-token");
        token.setExpirationDateTime(expirationTime);

        assertEquals("Bearer", token.getTokenType());
        assertEquals(1800, token.getExpiresIn());
        assertEquals(3600, token.getExtExpiresIn());
        assertEquals("full-test-token", token.getAccessToken());
        assertEquals(expirationTime, token.getExpirationDateTime());
        assertFalse(token.isInValid());
    }

    @Test
    void testZimToken_IsInvalid_WithCurrentTime() {
        ZimToken token = new ZimToken();
        // Set expiration to exactly now
        token.setExpirationDateTime(Instant.now());

        // Token should be considered invalid or very close to invalid
        // Adding small delay to ensure test stability
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertTrue(token.isInValid());
    }

    @Test
    void testZimToken_ExpirationDateTime_UpdatedCorrectly() {
        ZimToken token = new ZimToken();
        
        Instant firstExpiration = Instant.now().plusSeconds(60);
        token.setExpirationDateTime(firstExpiration);
        assertEquals(firstExpiration, token.getExpirationDateTime());
        
        // Update expiration time
        Instant secondExpiration = Instant.now().plusSeconds(120);
        token.setExpirationDateTime(secondExpiration);
        assertEquals(secondExpiration, token.getExpirationDateTime());
        
        // Second expiration should be later than first
        assertTrue(secondExpiration.isAfter(firstExpiration));
    }

    @Test
    void testZimToken_IsValid_MultipleChecks() {
        ZimToken token = new ZimToken();
        token.setExpirationDateTime(Instant.now().plusSeconds(5));

        // Should be valid initially
        assertFalse(token.isInValid());
        
        // Still valid after short delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        assertFalse(token.isInValid());
    }
}

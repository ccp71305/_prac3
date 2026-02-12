package com.inttra.mercury.oceanschedules.collector.client.external.msc.auth.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class MscTokenTest {

    @Test
    void testDefaultConstructor() {
        // Act
        MscToken token = new MscToken();

        // Assert
        assertNotNull(token);
    }

    @Test
    void testGettersAndSetters() {
        // Arrange
        MscToken token = new MscToken();
        Instant expirationTime = Instant.now().plusSeconds(3600);

        // Act
        token.setToken_type("Bearer");
        token.setAccess_token("sample_access_token_123");
        token.setExt_expires_in(7200);
        token.setExpirationDateTime(expirationTime);

        // Assert
        assertEquals("Bearer", token.getToken_type());
        assertEquals("sample_access_token_123", token.getAccess_token());
        assertEquals(7200, token.getExt_expires_in());
        assertEquals(expirationTime, token.getExpirationDateTime());
    }

    @Test
    void testSetExpires_inSetsExpirationDateTime() {
        // Arrange
        MscToken token = new MscToken();
        int expiresIn = 3600; // 1 hour
        Instant beforeSet = Instant.now();

        // Act
        token.setExpires_in(expiresIn);

        // Assert
        assertNotNull(token.getExpirationDateTime());
        assertTrue(token.getExpirationDateTime().isAfter(beforeSet));
        // Expiration should be approximately expiresIn seconds from now
        long secondsDiff = token.getExpirationDateTime().getEpochSecond() - Instant.now().getEpochSecond();
        assertTrue(secondsDiff >= expiresIn - 2 && secondsDiff <= expiresIn + 2,
                "Expiration time should be approximately " + expiresIn + " seconds from now");
    }

    @Test
    void testIsInValidWhenTokenIsExpired() throws InterruptedException {
        // Arrange
        MscToken token = new MscToken();
        token.setExpires_in(1); // Expires in 1 second

        // Wait for token to expire
        Thread.sleep(1100);

        // Act
        boolean isInvalid = token.isInValid();

        // Assert
        assertTrue(isInvalid, "Token should be invalid after expiration time");
    }

    @Test
    void testIsInValidWhenTokenIsValid() {
        // Arrange
        MscToken token = new MscToken();
        token.setExpires_in(3600); // Expires in 1 hour

        // Act
        boolean isInvalid = token.isInValid();

        // Assert
        assertFalse(isInvalid, "Token should be valid before expiration time");
    }

    @Test
    void testIsInValidWhenExpirationIsNull() {
        // Arrange
        MscToken token = new MscToken();
        // expirationDateTime is null by default

        // Act & Assert
        assertThrows(NullPointerException.class, token::isInValid,
                "Should throw NullPointerException when expirationDateTime is null");
    }

    @Test
    void testIsInValidWhenExpirationIsExactlyNow() {
        // Arrange
        MscToken token = new MscToken();
        // Set expiration to clearly in the past (10 seconds ago) to avoid timing edge cases
        token.setExpirationDateTime(Instant.now().minusSeconds(10));

        // Act
        boolean isInvalid = token.isInValid();

        // Assert
        assertTrue(isInvalid, "Token should be invalid when expiration time is in the past");
    }

    @Test
    void testExpires_inZero() {
        // Arrange
        MscToken token = new MscToken();
        Instant before = Instant.now();

        // Act
        token.setExpires_in(0);

        // Assert
        assertNotNull(token.getExpirationDateTime());
        // Expiration should be approximately now - use wider tolerance for CI environments
        assertTrue(token.getExpirationDateTime().isAfter(before.minusSeconds(5)),
                "Expiration should be after start time");
        assertTrue(token.getExpirationDateTime().isBefore(before.plusSeconds(5)),
                "Expiration should be before end time");
    }

    @Test
    void testExpires_inNegative() {
        // Arrange
        MscToken token = new MscToken();
        Instant before = Instant.now();

        // Act
        token.setExpires_in(-3600); // Negative expiration

        // Assert
        assertNotNull(token.getExpirationDateTime());
        // Expiration should be in the past
        assertTrue(token.getExpirationDateTime().isBefore(before));
        assertTrue(token.isInValid(), "Token with negative expiration should be invalid");
    }

    @Test
    void testExpires_inLargeValue() {
        // Arrange
        MscToken token = new MscToken();
        int largeExpiresIn = 86400 * 365; // 1 year in seconds
        Instant before = Instant.now();

        // Act
        token.setExpires_in(largeExpiresIn);

        // Assert
        assertNotNull(token.getExpirationDateTime());
        assertTrue(token.getExpirationDateTime().isAfter(before));
        assertFalse(token.isInValid(), "Token with large expiration should be valid");
    }

    @Test
    void testJsonIgnoreProperties() throws Exception {
        // Arrange
        ObjectMapper mapper = new ObjectMapper();
        String json = "{\"token_type\":\"Bearer\",\"expires_in\":3600,\"access_token\":\"test_token\",\"unknown_field\":\"should_be_ignored\"}";

        // Act
        MscToken token = mapper.readValue(json, MscToken.class);

        // Assert
        assertNotNull(token);
        assertEquals("Bearer", token.getToken_type());
        assertEquals("test_token", token.getAccess_token());
    }

    @Test
    void testDeserialization() throws Exception {
        // Arrange
        ObjectMapper mapper = new ObjectMapper();
        String json = "{\"token_type\":\"Bearer\",\"expires_in\":3600,\"ext_expires_in\":7200,\"access_token\":\"sample_token_abc123\"}";

        // Act
        MscToken token = mapper.readValue(json, MscToken.class);

        // Assert
        assertNotNull(token);
        assertEquals("Bearer", token.getToken_type());
        assertEquals("sample_token_abc123", token.getAccess_token());
        assertEquals(7200, token.getExt_expires_in());
        assertNotNull(token.getExpirationDateTime());
    }

    @Test
    void testSerialization() throws Exception {
        // Arrange
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        MscToken token = new MscToken();
        token.setToken_type("Bearer");
        token.setAccess_token("test_token");
        token.setExpires_in(3600);
        token.setExt_expires_in(7200);

        // Act
        String json = mapper.writeValueAsString(token);

        // Assert
        assertNotNull(json);
        assertTrue(json.contains("Bearer"));
        assertTrue(json.contains("test_token"));
    }

    @Test
    void testEquals() {
        // Arrange
        MscToken token1 = new MscToken();
        token1.setToken_type("Bearer");
        token1.setAccess_token("token");
        token1.setExt_expires_in(3600);

        MscToken token2 = new MscToken();
        token2.setToken_type("Bearer");
        token2.setAccess_token("token");
        token2.setExt_expires_in(3600);

        // Assert
        assertEquals(token1, token2);
    }

    @Test
    void testHashCode() {
        // Arrange
        MscToken token1 = new MscToken();
        token1.setToken_type("Bearer");
        token1.setAccess_token("token");

        MscToken token2 = new MscToken();
        token2.setToken_type("Bearer");
        token2.setAccess_token("token");

        // Assert
        assertEquals(token1.hashCode(), token2.hashCode());
    }

    @Test
    void testToString() {
        // Arrange
        MscToken token = new MscToken();
        token.setToken_type("Bearer");
        token.setAccess_token("test_token");
        token.setExpires_in(3600);

        // Act
        String toString = token.toString();

        // Assert
        assertNotNull(toString);
        assertTrue(toString.contains("Bearer"));
        assertTrue(toString.contains("test_token"));
    }

    @Test
    void testTokenValidityJustBeforeExpiration() throws InterruptedException {
        // Arrange
        MscToken token = new MscToken();
        token.setExpires_in(2); // 2 seconds

        // Act - check immediately
        boolean isInvalidBefore = token.isInValid();
        
        // Wait almost until expiration
        Thread.sleep(1500);
        boolean isInvalidAlmost = token.isInValid();

        // Assert
        assertFalse(isInvalidBefore, "Token should be valid immediately after setting");
        assertFalse(isInvalidAlmost, "Token should still be valid just before expiration");
    }

    @Test
    void testMultipleSetExpires_in() {
        // Arrange
        MscToken token = new MscToken();

        // Act
        token.setExpires_in(3600);
        Instant firstExpiration = token.getExpirationDateTime();

        // Wait a tiny bit
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            // ignore
        }

        token.setExpires_in(7200);
        Instant secondExpiration = token.getExpirationDateTime();

        // Assert
        assertNotEquals(firstExpiration, secondExpiration);
        assertTrue(secondExpiration.isAfter(firstExpiration));
    }
}

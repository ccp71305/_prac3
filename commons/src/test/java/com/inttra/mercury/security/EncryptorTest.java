package com.inttra.mercury.security;

import org.junit.Test;

import static org.junit.Assert.*;

public class EncryptorTest {
    private Encryptor encryptor;

    @Test(expected = IllegalArgumentException.class)
    public void missingPassword() {
        encryptor = new Encryptor(null, "salt");
        fail("Should have failed with an exception");
    }

    @Test(expected = IllegalArgumentException.class)
    public void missingSalt() {
        encryptor = new Encryptor("password", "");
        fail("Should have failed with an exception");
    }

    @Test
    public void encrypt() {
        String value = "value";
        encryptor = new Encryptor("password", "salt");
        String encryptedValue = encryptor.encrypt(value);
        assertNotNull(encryptedValue);
    }

    @Test
    public void decrypt() {
        String value = "value";
        encryptor = new Encryptor("password", "salt");
        String encryptedValue = encryptor.encrypt(value);
        String decryptedValue = encryptor.decrypt(encryptedValue);
        assertEquals(value, decryptedValue);
    }
}
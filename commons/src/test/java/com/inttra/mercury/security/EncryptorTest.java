package com.inttra.mercury.security;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;


public class EncryptorTest {
    private Encryptor encryptor;

    @Test(expected = IllegalArgumentException.class)
    public void missingPassword() {
        encryptor = new Encryptor(null, "salt");
    }

    @Test(expected = IllegalArgumentException.class)
    public void missingSalt() {
        encryptor = new Encryptor("password", "");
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
        String value = "val ue";
        encryptor = new Encryptor("password", "salt");
        String encryptedValue = encryptor.encrypt(value);
        String decryptedValue = encryptor.decrypt(encryptedValue);
        assertEquals(value, decryptedValue);
    }

    @Test
    public void decryptEmpty() {
        String value = "";
        encryptor = new Encryptor("password", "salt");
        String encryptedValue = encryptor.encrypt(value);
        String decryptedValue = encryptor.decrypt(encryptedValue);
        assertEquals(value, decryptedValue);
    }
}
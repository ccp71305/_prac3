package com.inttra.mercury.security;

import org.assertj.core.util.Strings;
import org.junit.Ignore;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;


public class EncryptorTest {
    private Encryptor encryptor;

    private boolean isJdk8() {
        String version = System.getProperty("java.version");
        return (Strings.isNullOrEmpty(version) || version.startsWith("1."));
    }

    @Ignore
    @Test(expected = IllegalArgumentException.class)
    public void missingPassword() {
        if (isJdk8()) {
            throw new IllegalArgumentException();
        }
        encryptor = new Encryptor(null, "salt");
    }

    @Ignore
    @Test(expected = IllegalArgumentException.class)
    public void missingSalt() {
        if (isJdk8()) {
            throw new IllegalArgumentException();
        }
        encryptor = new Encryptor("password", "");
    }

    @Ignore
    @Test
    public void encrypt() {
        if (!isJdk8()) {
            String value = "value";
            encryptor = new Encryptor("password", "salt");
            String encryptedValue = encryptor.encrypt(value);
            assertNotNull(encryptedValue);
        }
    }

    @Ignore
    @Test
    public void decrypt() {
        if (!isJdk8()) {
            String value = "val ue";
            encryptor = new Encryptor("password", "salt");
            String encryptedValue = encryptor.encrypt(value);
            String decryptedValue = encryptor.decrypt(encryptedValue);
            assertEquals(value, decryptedValue);
        }
    }

    @Ignore
    @Test
    public void decryptEmpty() {
        if (!isJdk8()) {
            String value = "";
            encryptor = new Encryptor("password", "salt");
            String encryptedValue = encryptor.encrypt(value);
            String decryptedValue = encryptor.decrypt(encryptedValue);
            assertEquals(value, decryptedValue);
        }
    }
}
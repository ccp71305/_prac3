package com.inttra.mercury.auth;

import com.inttra.mercury.config.ParameterStoreLookup;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class EncryptionUtilityTest {
    private ParameterStoreLookup parameterStoreLookup;
    private EncryptionUtility encryptionUtility;

    @Before
    public void setUp() throws Exception {
        parameterStoreLookup = mock(ParameterStoreLookup.class);
        encryptionUtility = new EncryptionUtility(parameterStoreLookup);
    }

    @Test(expected = IllegalArgumentException.class)
    public void noSaltTest() {
        when(parameterStoreLookup.lookup(anyString())).thenReturn("");
        encryptionUtility.encrypt("salt", "password");
        fail("Exception not thrown");
    }

    @Test
    public void encrypt() {
        when(parameterStoreLookup.lookup(anyString())).thenReturn("password");
        String encryptedValue = encryptionUtility.encrypt("key", "secret");
        assertNotNull(encryptedValue);
    }

    @Test
    public void decrypt() {
        String previouslyEncryptedValue = "584a0ce702b43897a8c6df2ccf164d4d6d54fe55e02fe3c2d876280e1d5a9352023735277c6f";
        String originalValue = "secret";
        when(parameterStoreLookup.lookup(anyString())).thenReturn("password");
        String newEncryptedValue = encryptionUtility.encrypt("key", originalValue);
        assertNotNull(newEncryptedValue);

        String newDecryptedValue = encryptionUtility.decrypt("key", newEncryptedValue);
        String previouslyDecryptedValue = encryptionUtility.decrypt("key", previouslyEncryptedValue);
        assertEquals(originalValue, newDecryptedValue);
        assertEquals(originalValue, previouslyDecryptedValue);
    }
}
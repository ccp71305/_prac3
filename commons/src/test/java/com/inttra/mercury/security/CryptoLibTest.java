package com.inttra.mercury.security;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class CryptoLibTest {

    private static CryptoLib cryptoLib;

    @Before
    public void setUp() throws Exception {
        cryptoLib = new CryptoLib(10);
    }

    @Test
    public void verifyHash() throws Exception {
        String hashedPassword = cryptoLib.hash("A6ejb4xaYR");
        System.out.println(hashedPassword);
        assertTrue(cryptoLib.verifyHash("Password-1", hashedPassword));
    }

}
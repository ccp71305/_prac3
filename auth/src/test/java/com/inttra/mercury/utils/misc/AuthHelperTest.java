package com.inttra.mercury.utils.misc;

import org.junit.Test;

import java.util.UUID;

public class AuthHelperTest {

    @Test
    public void testTokenCookie() {
        System.out.println(AuthHelper.buildTokenCookieString(UUID.randomUUID().toString(), ".inttra.com"));
    }
}
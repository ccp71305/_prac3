package com.inttra.mercury.utils.misc;

import org.junit.Test;

import java.util.UUID;

import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_TOKEN;

public class AuthHelperTest {

    @Test
    public void testTokenCookie() {
        System.out.println(AuthHelper.buildTokenCookieString(COOKIE_NAME_TOKEN, UUID.randomUUID().toString(), ".inttra.com"));
    }
}
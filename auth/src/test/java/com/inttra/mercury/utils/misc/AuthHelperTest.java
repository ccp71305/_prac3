package com.inttra.mercury.utils.misc;

import org.junit.Test;

import java.util.UUID;

import static com.inttra.mercury.utils.sso.Constants.COOKIE_KEY_HTTP_ONLY;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_KEY_SECURE;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_SESSION_KEY;
import static com.inttra.mercury.utils.sso.Constants.COOKIE_NAME_TOKEN;
import static org.junit.Assert.assertTrue;

public class AuthHelperTest {

    @Test
    public void testTokenCookie() {
        System.out.println(AuthHelper.buildTokenCookieString(COOKIE_NAME_TOKEN, UUID.randomUUID().toString(), ".inttra.com"));
    }

    @Test
    public void testBuildSessionKeyCookieString_WhenCookieBuilt_IncludesSecureFlag() {
        String cookie = AuthHelper.buildSessionKeyCookieString(COOKIE_NAME_SESSION_KEY, UUID.randomUUID().toString(), ".inttra.com");

        assertTrue(cookie.contains(COOKIE_KEY_SECURE + ";"));
    }

    @Test
    public void testBuildSessionKeyCookieString_WhenCookieBuilt_IncludesHttpOnlyFlag() {
        String cookie = AuthHelper.buildSessionKeyCookieString(COOKIE_NAME_SESSION_KEY, UUID.randomUUID().toString(), ".inttra.com");

        assertTrue(cookie.contains(COOKIE_KEY_HTTP_ONLY + ";"));
    }
}
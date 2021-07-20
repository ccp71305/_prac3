package com.inttra.mercury.sso.oauth.common;

import org.junit.Test;

import static org.junit.Assert.*;

public class OAuthUtilsTest {

    @Test
    public void getRandomString() {
        String randomString = OAuthUtils.getRandomString();
        System.out.println(randomString);
    }
}

package com.inttra.mercury.partnerintegration;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Date;

public class TokenTest {

    @Test
    public void testIsValid_fixedTimeout_true() {
        Token token = new Token();
        token.setTokenExpiryType(Token.FIXED_TIMEOUT);
        token.setTokenGeneratedUtc(new Date());
        token.setTokenTtl(10_000); // far in future
        Assertions.assertTrue(token.isValid());
    }

    @Test
    public void testIsValid_inactivityTimeout_true() {
        Token token = new Token();
        token.setTokenExpiryType(Token.INACTIVITY_TIMEOUT);
        token.setTokenLastAccessUtc(new Date());
        token.setTokenTtl(10_000);
        Assertions.assertTrue(token.isValid());
    }

    @Test
    public void testIsValid_missingDates_false() {
        Token token = new Token();
        token.setTokenExpiryType(Token.FIXED_TIMEOUT);
        token.setTokenTtl(1);
        Assertions.assertFalse(token.isValid());
    }
}

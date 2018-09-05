package com.inttra.mercury.utils.email;

import org.junit.Test;

import static org.junit.Assert.*;

public class EmailValidatorTest {

    @Test
    public void validate() throws Exception {
        EmailValidator emailValidator = new EmailValidator();
        assertFalse(emailValidator.validate("abcde"));
        assertTrue(emailValidator.validate("a@b.com"));

        assertTrue(emailValidator.validate("user@domain.com"));
        assertTrue(emailValidator.validate("user@domain.co.in"));
        assertTrue(emailValidator.validate("user.name@domain.com"));
        assertTrue(emailValidator.validate("user_name@domain.com"));
        assertTrue(emailValidator.validate("username@yahoo.corporate.in"));
        assertTrue(emailValidator.validate("username@yahoo.corporate.in.fun"));
        assertTrue(emailValidator.validate("username.password.whatever@yahoo.corporate.in.fun"));
        assertTrue(emailValidator.validate("username.{}@yahoo.corporate.in.fun"));
        assertTrue(emailValidator.validate("username.!#$%&'*+-/=?^_`{|}~@yahoo.corporate.in.fun"));
        assertTrue(emailValidator.validate("username...@yahoo.corporate.in.fun"));

        assertFalse(emailValidator.validate(".username@yahoo.com"));
        assertFalse(emailValidator.validate("username@yahoo..com"));
        assertFalse(emailValidator.validate("username@yahoo.c"));
        assertFalse(emailValidator.validate("username@yahoo.com."));
        assertFalse(emailValidator.validate("username@yahoo.corporate"));
    }

}
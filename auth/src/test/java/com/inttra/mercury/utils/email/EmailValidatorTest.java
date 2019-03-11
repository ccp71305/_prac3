package com.inttra.mercury.utils.email;

import org.junit.Test;

import static org.junit.Assert.*;

public class EmailValidatorTest {

    @Test
    public void validate() {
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

        assertTrue(emailValidator.validate(".username@yahoo.com"));
        assertTrue(emailValidator.validate("username@yahoo..com"));
        assertTrue(emailValidator.validate("username@yahoo.c"));
        assertTrue(emailValidator.validate("username@yahoo.com."));
        assertTrue(emailValidator.validate("username@yahoo.corporate"));

        assertFalse(emailValidator.validate("random@mailinator.com"));
        assertFalse(emailValidator.validate("random@mailiNAtor.com  "));
        assertFalse(emailValidator.validate("mailinator.com"));
    }

}
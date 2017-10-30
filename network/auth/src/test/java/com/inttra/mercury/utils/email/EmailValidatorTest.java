package com.inttra.mercury.utils.email;

import org.junit.Test;

import static org.junit.Assert.*;

public class EmailValidatorTest {

    @Test
    public void validate() throws Exception {
        EmailValidator emailValidator = new EmailValidator();
        assertFalse(emailValidator.validate("abcde"));
        assertTrue(emailValidator.validate("a@b.com"));
    }

}
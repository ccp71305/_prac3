package com.inttra.mercury.utils.email;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EmailValidator {

    private Pattern pattern;
    private Matcher matcher;

    /*
    Email Pattern
        Allows Uppercase and lowercase English letters (a-z, A-Z)
        Allows Digits 0 to 9
        Allows Characters ! # $ % & ' * + - / = ? ^ _ ` { | } ~ Character.
        (dot, period, full stop) provided that it is not the first or last character,
        (dot, period, full stop) does not appear two or more times consecutively.
        TODO: Need to validate the allowed character set policy for email (user login)
     */
    private static final String EMAIL_PATTERN =
            "^[\\w!#$%&'*+/=?`{|}~^-]+(?:\\.[\\w!#$%&'*+-/=?^_`{|}~]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,6}$";

    public EmailValidator() {
        pattern = Pattern.compile(EMAIL_PATTERN);
    }

    /**
     * Validate hex with regular expression
     *
     * @param hex
     *            hex for validation
     * @return true valid hex, false invalid hex
     */
    public boolean validate(final String hex) {
        matcher = pattern.matcher(hex);
        return matcher.matches();
    }
}
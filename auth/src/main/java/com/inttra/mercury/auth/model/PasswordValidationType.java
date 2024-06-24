package com.inttra.mercury.auth.model;

import lombok.Getter;

import javax.validation.constraints.NotEmpty;

/**
 * Enum to define the types of password validations.
 * Also includes Regex(optional) and error message
 */
public enum PasswordValidationType {

    PasswordLength("^.{14,25}$","Must be 14 - 25 characters in length."),

    CharsetMandate("^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=]).{1,25}$","Must include at least 1 number, 1 upper case letter, and 1 lower case letter  and 1 special character from @#$%^&+= ."),

    CharsetUnsupported("[^\\x20-\\x7E]",  "Must not include spaces or unsupported characters."),

    CommonWords(null, "Must not be a commonly used words."),

    CommonPasswords(null, "Must not be a commonly used passwords."),

    KeyboardSequences(null, "Must not include keyboard sequences(ex. 12345678, asdfghjk)"),

    ExistingPassword(null, "Must not be the password already used");

    @Getter
    String errorMessage;

    @Getter
    String regex;
    PasswordValidationType(String regex, @NotEmpty String errorMessage) {
        this.regex = regex;
        this.errorMessage = errorMessage;
    }
}

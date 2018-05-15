package com.inttra.mercury.users.service;

import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.PasswordValidation;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class PasswordValidationService {
    private static final String VALIDATION_TYPE_LENGTH="PasswordLength";
    private static final String VALIDATION_MESSAGE_LENGTH="Must be 8 - 25 characters in length.";

    private static final String VALIDATION_CHARSET_REGEX="^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z]).{8,25}$";
    private static final String VALIDATION_TYPE_CHARSET="CharsetRequirement";
    private static final String VALIDATION_MESSAGE_CHARSET="Must include at least 1 number, 1 upper case letter, and 1 lower case letter.";

    private static final String VALIDATION_SPACES_REGEX="(.*)\\s";
    private static final String VALIDATION_SPECIAL_CHAR_REGEX="[^\\x20-\\x7E]";
    private static final String VALIDATION_TYPE_CHAR_UNSUPPORTED="UnsupportedChars";
    private static final String VALIDATION_MESSAGE_CHAR_UNSUPPORTED="Must not include spaces or unsupported characters.";

    private final Pattern patternCharset;
    private final Pattern patternSpaces;
    private final Pattern patternExcludedChars;

    public PasswordValidationService(){
        patternCharset = Pattern.compile(VALIDATION_CHARSET_REGEX);
        patternSpaces = Pattern.compile(VALIDATION_SPACES_REGEX);
        patternExcludedChars = Pattern.compile(VALIDATION_SPECIAL_CHAR_REGEX);
    }

    public List<PasswordValidation> validatePassword(String password) {
        List<PasswordValidation> passwordValidations = new ArrayList<>();

        passwordValidations.add(validatePasswordLength(password));
        passwordValidations.add(validatePasswordCharset(password));
        passwordValidations.add(validatePasswordUnsupported(password));

        return passwordValidations;
    }

    private PasswordValidation validatePasswordLength(String password) {
        PasswordValidation passwordValidationLength =PasswordValidation.builder()
                .validationType(VALIDATION_TYPE_LENGTH)
                .validationMessage(VALIDATION_MESSAGE_LENGTH)
                .build();

        if (!Strings.isNullOrEmpty(password) && password.length() >= 8 && password.length() <= 25) {
            passwordValidationLength.setValidationStatus(true);
        } else {
            passwordValidationLength.setValidationStatus(false);
        }

        return passwordValidationLength;
    }

    private PasswordValidation validatePasswordCharset(String password) {
        PasswordValidation passwordValidationCharset =PasswordValidation.builder()
                .validationType(VALIDATION_TYPE_CHARSET)
                .validationMessage(VALIDATION_MESSAGE_CHARSET)
                .build();

        if (!Strings.isNullOrEmpty(password) && patternCharset.matcher(password).matches()) {
            passwordValidationCharset.setValidationStatus(true);
        } else {
            passwordValidationCharset.setValidationStatus(false);
        }

        return passwordValidationCharset;
    }

    private PasswordValidation validatePasswordUnsupported(String password) {
        PasswordValidation passwordValidationUnsupported =PasswordValidation.builder()
                .validationType(VALIDATION_TYPE_CHAR_UNSUPPORTED)
                .validationMessage(VALIDATION_MESSAGE_CHAR_UNSUPPORTED)
                .build();

        if (!Strings.isNullOrEmpty(password) && !(patternExcludedChars.matcher(password).matches())) {
            passwordValidationUnsupported.setValidationStatus(true);
        } else {
            passwordValidationUnsupported.setValidationStatus(false);
        }

        return passwordValidationUnsupported;
    }

}

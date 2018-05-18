package com.inttra.mercury.users.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.users.persistence.UserDao;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class PasswordValidationService {
    private static final String VALIDATION_TYPE_LENGTH="PasswordLength";
    private static final String VALIDATION_MESSAGE_LENGTH="Must be 8 - 25 characters in length.";

    private static final String VALIDATION_CHARSET_REGEX="^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z]).{8,25}$";
    private static final String VALIDATION_TYPE_CHARSET="CharsetRequirement";
    private static final String VALIDATION_MESSAGE_CHARSET="Must include at least 1 number, 1 upper case letter, and 1 lower case letter.";

    private static final String VALIDATION_SPECIAL_CHAR_REGEX="[^\\x20-\\x7E]";
    private static final String VALIDATION_TYPE_CHAR_UNSUPPORTED="UnsupportedChars";
    private static final String VALIDATION_MESSAGE_CHAR_UNSUPPORTED="Must not include spaces or unsupported characters.";

    private static final String VALIDATION_TYPE_COMMON_WORDS="CommonWords";
    private static final String VALIDATION_MESSAGE_COMMON_WORDS="Must not be a commonly used password.";

    private static final String VALIDATION_TYPE_SEQ="KeyboardSequences";
    private static final String VALIDATION_MESSAGE_SEQ="Must not include keyboard sequences(ex. 12345678, asdfghjk)";

    private final Pattern patternCharset;
    private final Pattern patternExcludedChars;

    private final UserDao userDao;

    @Inject
    public PasswordValidationService(UserDao userDao){
        patternCharset = Pattern.compile(VALIDATION_CHARSET_REGEX);
        patternExcludedChars = Pattern.compile(VALIDATION_SPECIAL_CHAR_REGEX);

        this.userDao = userDao;
    }

    public List<PasswordValidation> validatePassword(String password) {
        List<PasswordValidation> passwordValidations = new ArrayList<>();

        passwordValidations.add(validatePasswordLength(password));
        passwordValidations.add(validatePasswordCharset(password));
        passwordValidations.add(validatePasswordUnsupported(password));
        passwordValidations.add(validateSequences(password));
        passwordValidations.add(validateCommonWords(password));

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

    private PasswordValidation validateSequences(String password) {
        PasswordValidation passwordValidationSequences =PasswordValidation.builder()
                .validationType(VALIDATION_TYPE_SEQ)
                .validationMessage(VALIDATION_MESSAGE_SEQ)
                .build();
        if (Strings.isNullOrEmpty(password)) {
            passwordValidationSequences.setValidationStatus(false);
        } else {
            List<String> passwordSequences = userDao.getPasswordSequences(password.toLowerCase());

            if (passwordSequences == null || passwordSequences.size() == 0) {
                passwordValidationSequences.setValidationStatus(true);
            } else {
                passwordValidationSequences.setValidationStatus(false);
            }
        }

        return passwordValidationSequences;
    }

    private PasswordValidation validateCommonWords(String password) {
        PasswordValidation passwordValidationCommonWords =PasswordValidation.builder()
                .validationType(VALIDATION_TYPE_COMMON_WORDS)
                .validationMessage(VALIDATION_MESSAGE_COMMON_WORDS)
                .build();

        if (Strings.isNullOrEmpty(password)) {
            passwordValidationCommonWords.setValidationStatus(false);
        } else {
            List<String> passwordSequences = userDao.getPasswordSequences(password);

            if (passwordSequences == null || passwordSequences.size() == 0) {
                passwordValidationCommonWords.setValidationStatus(true);
            } else {
                passwordValidationCommonWords.setValidationStatus(false);
            }
        }

        return passwordValidationCommonWords;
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
        if (Strings.isNullOrEmpty(password)
                || patternExcludedChars.matcher(password).matches()
                || password.contains(" ")) {
            passwordValidationUnsupported.setValidationStatus(false);
        } else {
            passwordValidationUnsupported.setValidationStatus(true);
        }

        return passwordValidationUnsupported;
    }

}


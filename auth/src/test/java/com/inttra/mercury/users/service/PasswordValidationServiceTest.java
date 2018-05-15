package com.inttra.mercury.users.service;

import com.inttra.mercury.auth.model.PasswordValidation;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class PasswordValidationServiceTest {

    private static final String VALIDATION_TYPE_LENGTH="PasswordLength";
    private static final String VALIDATION_TYPE_CHARSET="CharsetRequirement";
    private static final String VALIDATION_TYPE_CHAR_UNSUPPORTED="UnsupportedChars";

    private static PasswordValidationService passwordValidationService;

    @BeforeClass
    public static void before() {
        passwordValidationService = new PasswordValidationService();
    }

    @Test
    public void validateNullPassword() {
        validatePasswordRule(null, VALIDATION_TYPE_LENGTH);
    }

    @Test
    public void validatePasswordMinLength() {
        validatePasswordRule("sdF1", VALIDATION_TYPE_LENGTH);
    }

    @Test
    public void validatePasswordMaxLength() {
        validatePasswordRule("sdF1wertyuiopasdfghjklzxcv", VALIDATION_TYPE_LENGTH);
    }

    @Test
    public void validatePasswordNumber() {
        validatePasswordRule("awdrgyJIL", VALIDATION_TYPE_CHARSET);
    }

    @Test
    public void validatePasswordUpper() {
        validatePasswordRule("123ghjklq", VALIDATION_TYPE_CHARSET);
    }

    @Test
    public void validatePasswordLower() {
        validatePasswordRule("123SDFGHJKL", VALIDATION_TYPE_CHARSET);
    }

    /*@Test
    public void validatePasswordUnsupported() {
        validatePasswordRule(" 123SD Fghjkl", VALIDATION_TYPE_CHAR_UNSUPPORTED);
        validatePasswordRule("123SDFghjkl", VALIDATION_TYPE_CHAR_UNSUPPORTED);
    }*/

    @Test
    public void validateRightPassword() {
        List<PasswordValidation> passwordValidations = passwordValidationService.validatePassword("123SDFghjkl");

        AtomicBoolean validationSuccess = new AtomicBoolean(true);
        passwordValidations.forEach(passwordValidation -> {
            if (!passwordValidation.isValidationStatus()) {
                validationSuccess.set(false);
            }
        });
        Assert.assertTrue(validationSuccess.get());
    }

    private void validatePasswordRule(String password, String validationRule) {
        List<PasswordValidation> passwordValidations = passwordValidationService.validatePassword(password);

        AtomicBoolean validationSuccess = new AtomicBoolean(false);
        passwordValidations.forEach(passwordValidation -> {
            System.out.println(validationRule + ": " + passwordValidation.getValidationType() + ": " + passwordValidation.isValidationStatus());
            if (passwordValidation.getValidationType().equals(validationRule)) {
                if (!passwordValidation.isValidationStatus()) {
                    validationSuccess.set(true);
                }
            }
        });
        Assert.assertTrue(validationSuccess.get());
    }
}
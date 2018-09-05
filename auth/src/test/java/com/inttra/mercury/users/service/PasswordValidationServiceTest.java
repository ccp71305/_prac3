package com.inttra.mercury.users.service;

import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.legalagreement.persistence.mapper.aurora.LegalAgreementMapper;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class PasswordValidationServiceTest {

    private static final String VALIDATION_TYPE_LENGTH="PasswordLength";
    private static final String VALIDATION_TYPE_CHARSET="CharsetRequirement";
    private static final String VALIDATION_TYPE_CHAR_UNSUPPORTED="UnsupportedChars";
    private static final String VALIDATION_TYPE_COMMON_WORDS="CommonWords";
    private static final String VALIDATION_TYPE_SEQ="KeyboardSequences";

    private static PasswordValidationService passwordValidationService;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(UserMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );

    @BeforeClass
    public static void setUp() {
        passwordValidationService = databaseRule.getInstance(PasswordValidationService.class);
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

    @Test
    public void validatePasswordUnsupported() {
        validatePasswordRule("123SD Fghjkl", VALIDATION_TYPE_CHAR_UNSUPPORTED);
    }

    @Test
    public void validatePasswordSequences() {
        validatePasswordRule("123456789", VALIDATION_TYPE_SEQ);
    }

    @Test
    public void validatePasswordCommonWords() {
        validatePasswordRule("sandrine", VALIDATION_TYPE_COMMON_WORDS);
    }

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
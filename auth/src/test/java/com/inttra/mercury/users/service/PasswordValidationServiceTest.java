package com.inttra.mercury.users.service;

import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.auth.model.PasswordValidationType;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapperReadOnly;
import com.inttra.mercury.users.providers.ptui.utils.MD5Util;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static com.inttra.mercury.auth.model.PasswordValidationType.CharsetMandate;
import static com.inttra.mercury.auth.model.PasswordValidationType.CharsetUnsupported;
import static com.inttra.mercury.auth.model.PasswordValidationType.CommonPasswords;
import static com.inttra.mercury.auth.model.PasswordValidationType.CommonWords;
import static com.inttra.mercury.auth.model.PasswordValidationType.ExistingPassword;
import static com.inttra.mercury.auth.model.PasswordValidationType.KeyboardSequences;
import static com.inttra.mercury.auth.model.PasswordValidationType.PasswordLength;

@Slf4j
public class PasswordValidationServiceTest {
    private static PasswordValidationService passwordValidationService;


    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(UserMapper.class, UserMapperReadOnly.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );

    @BeforeClass
    public static void setUp() {
        passwordValidationService = databaseRule.getInstance(PasswordValidationService.class);
    }

    @Test
    public void validateNullPassword() {
        Assert.assertFalse(validatePasswordRule(null, null, PasswordLength));
        Assert.assertFalse(validatePasswordRule("", null, PasswordLength));
    }

    @Test
    public void validatePasswordMinLength() {
        Assert.assertFalse(validatePasswordRule("sdF1",  null, PasswordLength));
        Assert.assertTrue(validatePasswordRule("hsjash12345678",  null, PasswordLength));
    }

    @Test
    public void validatePasswordMaxLength() {
        Assert.assertTrue(validatePasswordRule("sdF1wertyuiopasdfghjklzxc",  null, PasswordLength));
        Assert.assertFalse(validatePasswordRule("sdF1wertyuiopasdfghjklzxc1",  null, PasswordLength));
    }

    @Test
    public void validateCharacterSet() {
        Assert.assertTrue(validatePasswordRule("awdrgy12JIL@",    null, CharsetMandate));
    }

    @Test
    public void validateNumber()  {
        Assert.assertFalse(validatePasswordRule("awdrgyJIL@",    null, CharsetMandate));  // Missing Number
    }

    @Test
    public void validatePasswordUpper() {
        Assert.assertFalse(validatePasswordRule("awdrgy12@",  null, CharsetMandate));
    }

    @Test
    public void validatePasswordLower() {
        Assert.assertFalse(validatePasswordRule("ASASASA12JIL@",   null, CharsetMandate));
    }

    @Test
    public void validatePasswordUnsupported() {
        Assert.assertFalse(validatePasswordRule("123SD Fghjkl",   null, CharsetUnsupported));
    }

    @Test
    public void validatePasswordSequences() {
        Assert.assertFalse(validatePasswordRule("123456789",    null, KeyboardSequences));
    }

    @Test
    public void validatePasswordCommonWords() {
        Assert.assertFalse(validatePasswordRule("sandrine",   null, CommonWords));
    }

    @Test
    public void validatePasswordCommonPasswords() {
        Assert.assertFalse(validatePasswordRule("Password123456",  null, CommonPasswords));
    }

    @Test
    public void validatePasswordCommonPasswordsUserFirstName() {
        Assert.assertFalse(validatePasswordRule("John123",  User.builder().firstName("John").surName("Smith").build(), CommonPasswords));
    }

    @Test
    public void validatePasswordCommonPasswordsUserLastName() {
        Assert.assertFalse(validatePasswordRule("Smith@",  User.builder().firstName("John").surName("Smith").build(), CommonPasswords));
    }

    @Test
    public void validateExistingPasswordCloud() {
        String existingPassword = new CryptoLib(10).hash("Smith@");
        Assert.assertFalse(validatePasswordRule("Smith@",  User.builder().userId(101).firstName("John").legacyUser(false).password(existingPassword).surName("John").build(), ExistingPassword));
    }

    @Test
    public void validateExistingPasswordLegacy() throws Exception {
        String existingPassword = MD5Util.generateDigest("Smith@");
        Assert.assertFalse(validatePasswordRule("Smith@",  User.builder().legacyUserId(101).firstName("John").legacyUser(true).password(existingPassword).surName("John").build(), ExistingPassword));
    }
    private boolean validatePasswordRule(String password, User user, PasswordValidationType passwordValidationType) {
        boolean validationStatus = passwordValidationService.validatePassword(password, user)
                .stream().filter(pValidation  -> passwordValidationType.name().equalsIgnoreCase(pValidation.getValidationType()))
                .map(PasswordValidation::isValidationStatus).findFirst().orElse(false);
        log.info("Validation Rule: " + passwordValidationType.name() + " - Status: " + validationStatus);
        return  validationStatus;
    }
}

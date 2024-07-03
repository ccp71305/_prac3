package com.inttra.mercury.users.service;

import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.auth.model.PasswordValidationType;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.ptui.utils.MD5Util;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static com.inttra.mercury.auth.model.PasswordValidationType.ExistingPassword;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Slf4j
public class PasswordValidationServiceMockTest {
    private PasswordValidationService passwordValidationService;

    private UserDao userDao;

    private CryptoLib cryptoLib;
    @Before
    public void setUp() throws IOException {
        userDao = mock(UserDao.class);
        cryptoLib = new CryptoLib(10);
        passwordValidationService = new PasswordValidationService(userDao, mock(PasswordSimilarityService.class), cryptoLib);
    }

    @Test
    public void validateExistingPasswordCloud() {
        String existingPassword = new CryptoLib(10).hash("Smith@");
        when(userDao.getUserPassword(eq(101))).thenReturn(existingPassword);
        Assert.assertFalse(validatePasswordRule("Smith@",  User.builder().userId(101).firstName("John").legacyUser(false).password(existingPassword).surName("John").build(), ExistingPassword));
    }

    @Test
    public void validateExistingPasswordLegacy() throws Exception {
        String existingPassword = MD5Util.generateDigest("Smith@");
        when(userDao.getLegacyUserPassword(eq(101))).thenReturn(existingPassword);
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

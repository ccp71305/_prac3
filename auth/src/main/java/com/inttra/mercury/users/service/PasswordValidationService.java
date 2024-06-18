package com.inttra.mercury.users.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.auth.model.PasswordValidationType;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.persistence.UserDao;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.regex.Pattern;

import static com.inttra.mercury.auth.model.PasswordValidationType.CharsetUnsupported;
import static com.inttra.mercury.auth.model.PasswordValidationType.PasswordLength;

public class PasswordValidationService {

    private PasswordSimilarityService passwordSimilarityService;
    private final UserDao userDao;

    @Inject
    public PasswordValidationService(UserDao userDao, PasswordSimilarityService passwordSimilarityService) throws IOException {
        this.userDao = userDao;
        this.passwordSimilarityService = passwordSimilarityService;
    }
    public List<PasswordValidation> validatePassword(String password, User recipientUser) {
        List<PasswordValidation> passwordValidationResults = new ArrayList<>();
       for (PasswordValidationType passwordValidationType : PasswordValidationType.values()) {
           BiPredicate<String, User> predicate = getPredicates(passwordValidationType);
           boolean validationStatus = predicate.test(password, recipientUser);
           passwordValidationResults.add(PasswordValidation.builder()
                           .validationType(passwordValidationType.name())
                           .validationStatus(validationStatus)
                           .validationMessage(passwordValidationType.getErrorMessage())
                   .build());
       }
       return passwordValidationResults;
    }

    private BiPredicate<String, User> getPredicates(PasswordValidationType passwordValidationType) {
        switch (passwordValidationType) {
            case PasswordLength:
                return (password, user) -> (!Strings.isNullOrEmpty(password) &&
                            Pattern.compile(PasswordLength.getRegex()).matcher(password).matches());

            case CharsetMandate:
                return (password, user) -> (!Strings.isNullOrEmpty(password) &&
                            Pattern.compile(PasswordValidationType.CharsetMandate.getRegex()).matcher(password).matches());

            case CharsetUnsupported:
                return (password, user) -> (!Strings.isNullOrEmpty(password)
                            && !Pattern.compile(CharsetUnsupported.getRegex()).matcher(password).matches()
                            && !password.contains(" "));

            case CommonWords:
                return (password, user) -> (!Strings.isNullOrEmpty(password) && userDao.getPasswordCommonWords(password).isEmpty());

            case KeyboardSequences:
                return (password, user) -> (!Strings.isNullOrEmpty(password) && userDao.getPasswordSequences(password.toLowerCase()).isEmpty());

            case CommonPasswords:
                return (password, user) -> (!Strings.isNullOrEmpty(password) && passwordSimilarityService.validate(password, user));

            default:
                throw new IllegalArgumentException("Invalid password validation type");

        }
    }

}


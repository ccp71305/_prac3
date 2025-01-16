package com.inttra.mercury.users.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.auth.model.PasswordValidationType;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.ptui.utils.MD5Util;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.regex.Pattern;

import static com.inttra.mercury.auth.model.PasswordValidationType.CharsetMandate;
import static com.inttra.mercury.auth.model.PasswordValidationType.CharsetUnsupported;
import static com.inttra.mercury.auth.model.PasswordValidationType.CommonPasswords;
import static com.inttra.mercury.auth.model.PasswordValidationType.CommonWords;
import static com.inttra.mercury.auth.model.PasswordValidationType.KeyboardSequences;
import static com.inttra.mercury.auth.model.PasswordValidationType.PasswordLength;

/**
 * Password Validation Service
 */
public class PasswordValidationService {

    private final PasswordSimilarityService passwordSimilarityService;
    private final UserDao userDao;
    private final CryptoLib cryptoLib;

    private final List<PasswordValidationType> FIRST_PASSWORD_VALIDATION_TYPES = List.of(PasswordLength, CharsetMandate, CharsetUnsupported, CommonWords, CommonPasswords, KeyboardSequences);


    @Inject
    public PasswordValidationService(UserDao userDao, PasswordSimilarityService passwordSimilarityService, CryptoLib cryptoLib) throws IOException {
        this.userDao = userDao;
        this.passwordSimilarityService = passwordSimilarityService;
        this.cryptoLib = cryptoLib;
    }

    /**
     * Validate password for all the defined validation type
     * if recipient User is null, This is a new user and only first set of validations are applied.
     * @param password
     * @param recipientUser
     * @return
     */
    public List<PasswordValidation> validatePassword(String password, User recipientUser) {
        return validate(password, recipientUser, (recipientUser == null ? FIRST_PASSWORD_VALIDATION_TYPES : Arrays.asList(PasswordValidationType.values())));
    }

    private List<PasswordValidation> validate(String password, User recipientUser, Collection<PasswordValidationType> passwordValidationTypes) {
        List<PasswordValidation> passwordValidationResults = new ArrayList<>();
        for (PasswordValidationType passwordValidationType : passwordValidationTypes) {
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

    /**
     * Validation predicates based on the validation type
     * 
     * 1. PasswordLength uses regex to validation if the lenght of the password is between 14 & 25
     * 2. Characterset Mandate -> uses regex to make sure at least 1 number, 1 uppercase, 1 lower case and 1 special character is used in the password.
     * 3. UnSupported characters -> uses regex to make sure unsupported characters are not used in the password.
     * 4. Common Words -> dataset of  common words to be avoided in the password.
     * 5. Common passwords -> Using Jaccard Similarity to make sure commons password and similar ones are not used.
     * 6. Keyboard sequence -> prevent some of the keyboard sequences.
     * 7. Existing password -> prevents re-using the same password.
     *
     * @param passwordValidationType
     * @return
     */
    private BiPredicate<String, User> getPredicates(PasswordValidationType passwordValidationType) {
        switch (passwordValidationType) {
            case PasswordLength:
                return (password, user) -> (!Strings.isNullOrEmpty(password) &&
                            Pattern.compile(PasswordLength.getRegex()).matcher(password).matches());

            case CharsetMandate:
                return (password, user) -> (!Strings.isNullOrEmpty(password) &&
                            Pattern.compile(CharsetMandate.getRegex()).matcher(password).matches());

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

            case ExistingPassword:
                return (password, user) -> checkIfUserhasSamePassword(password, user);

            default:
                throw new IllegalArgumentException("Invalid password validation type");

        }
    }

    private boolean checkIfUserhasSamePassword(String password, User recipientUser) {
        if(!Strings.isNullOrEmpty(password)) {
            try {
                String recipientPassword = getUserPassword(recipientUser);
                if(recipientUser != null && !Strings.isNullOrEmpty(recipientPassword)) {
                    return recipientUser.isLegacyUser() ?
                            !MD5Util.generateDigest(password).equals(recipientPassword) :
                            !cryptoLib.verifyHash(password, recipientPassword);
                }
                else {
                    return true;
                }
            }
            catch (Exception ex) {
                //  do nothing
            }
            // return true if user is missing
        }
        return false;
    }

    private String getUserPassword(User recipientUser) {
        if(recipientUser != null ) {
            if(Strings.isNullOrEmpty(recipientUser.getPassword())) {
                return recipientUser.isLegacyUser() ? userDao.getLegacyUserPassword(recipientUser.getLegacyUserId()) : userDao.getUserPassword(recipientUser.getUserId());
            }
            return recipientUser.getPassword();
        }
        return null;
    }

}


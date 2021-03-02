package com.inttra.mercury.user.service;

import com.google.inject.Inject;
import com.inttra.mercury.user.persistence.mercury.UserDao;
import com.inttra.mercury.user.utils.EmailValidator;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class UserService {

    private UserDao userDao;
    private EmailValidator emailValidator;

    @Inject
    public UserService(UserDao userDao, EmailValidator emailValidator) {
        this.userDao = userDao;
        this.emailValidator = emailValidator;
    }

    public String getInttraCompanyIdForUserLogin(String loginName) {
        return userDao.getInttraCompanyIdForUserLogin(loginName);
    }

    public boolean validateUserEmailAddress(String emailAddress) {
        return emailValidator.validate(emailAddress);
    }

    public boolean emailAddressExists(String emailAddress) {
        return userDao.getUserByLoginName(emailAddress) != null;
    }
}

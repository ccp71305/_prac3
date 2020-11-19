package com.inttra.mercury.users.service;

import com.google.inject.Inject;
import com.inttra.mercury.users.persistence.UserDao;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class UserService {

    private UserDao userDao;

    @Inject
    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public String getInttraCompanyIdForUserLogin(String loginName) {
        return userDao.getInttraCompanyIdForUserLogin(loginName);
    }
}

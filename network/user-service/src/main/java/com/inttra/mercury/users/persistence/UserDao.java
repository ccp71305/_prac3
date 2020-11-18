package com.inttra.mercury.users.persistence;

import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class UserDao {

    private UserReadOnlyMapper userReadOnlyMapper;

    @Inject
    public UserDao(UserReadOnlyMapper userReadOnlyMapper) {
        this.userReadOnlyMapper = userReadOnlyMapper;
    }

    public String getInttraCompanyIdForUserLogin(String loginName) {
        return userReadOnlyMapper.getInttraCompanyIdForUserLogin(loginName);
    }
}

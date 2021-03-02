package com.inttra.mercury.user.persistence.mercury;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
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

    public User getUserByLoginName(String loginName){
        return userReadOnlyMapper.getUserByLoginName(loginName);
    }
}

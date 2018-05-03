package com.inttra.mercury.users.providers.ptui;

import com.inttra.mercury.users.persistence.PTUIUserDao;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;

public class PTUIUserService {

    private final PTUIUserDao ptuiUserDao;

    public PTUIUserService(PTUIUserDao ptuiUserDao) {
        this.ptuiUserDao = ptuiUserDao;
    }

    public PTUIUserDetails getUserDetailsByLogin(String loginName) {
        return ptuiUserDao.getUserDetailsForLoginName(loginName);
    }

    public PTUIUserDetails validateUserLogin(String loginName, String password) {
        return ptuiUserDao.getUserDetailsForLoginName(loginName);
    }
}

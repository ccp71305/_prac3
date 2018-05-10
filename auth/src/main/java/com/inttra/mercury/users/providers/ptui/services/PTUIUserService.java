package com.inttra.mercury.users.providers.ptui.services;

import com.google.inject.Inject;
import com.inttra.mercury.users.providers.ptui.persistence.PTUIUserDao;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.utils.MD5Util;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;

public class PTUIUserService {

    private final PTUIUserDao ptuiUserDao;

    @Inject
    public PTUIUserService(PTUIUserDao ptuiUserDao) {
        this.ptuiUserDao = ptuiUserDao;
    }

    public PTUIUserDetails getUserDetailsByLogin(String loginName) {
        return ptuiUserDao.getUserDetailsForLoginName(loginName);
    }

    public PTUIUserDetails getUserDetailsByUserId(int userId) {
        return ptuiUserDao.getUserDetailsForUserId(userId);
    }

    public PTUIUserDetails validateUserLogin(String loginName, String password) {
        PTUIUserDetails ptuiUserDetails = ptuiUserDao.getUserDetailsForLoginName(loginName);
        try {
            if (ptuiUserDetails != null && MD5Util.generateDigest(password).equals(ptuiUserDetails.getPassword())) {
                return ptuiUserDetails;
            } else {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
        } catch (Exception e) {
            throw new WebApplicationException("MD5 Digest Failed", Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    public void updateUserLegalAgreement(PTUIUserDetails ptuiUserDetails) {
        ptuiUserDao.updateUserLegalAgreement(ptuiUserDetails);
    }
}

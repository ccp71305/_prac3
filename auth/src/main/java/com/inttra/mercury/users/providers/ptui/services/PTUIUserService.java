package com.inttra.mercury.users.providers.ptui.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.users.providers.ptui.persistence.PTUIUserDao;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.utils.MD5Util;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;

@Slf4j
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
        if (ptuiUserDetails != null && !(Strings.isNullOrEmpty(ptuiUserDetails.getPassword()))) {
            boolean passwordMatch = false;

            try {
                passwordMatch = MD5Util.generateDigest(password).equals(ptuiUserDetails.getPassword());
            } catch (Exception e) {
                log.error("MD5 Parse Exception", e);
                throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
            }

            if (passwordMatch) {
                return ptuiUserDetails;
            } else {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    public void updateUserLegalAgreement(PTUIUserDetails ptuiUserDetails) {
        ptuiUserDao.updateUserLegalAgreement(ptuiUserDetails);
    }
}

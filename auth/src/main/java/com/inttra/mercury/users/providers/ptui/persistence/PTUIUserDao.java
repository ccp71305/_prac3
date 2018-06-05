package com.inttra.mercury.users.providers.ptui.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;

import java.util.Date;
import java.util.List;

public class PTUIUserDao {

    @Inject
    private PTUIUserMapper mapper;

    public PTUIUserDetails getUserDetailsForLoginName(String loginName) {
        return mapper.getUserDetailsByLogin(loginName);
    }

    public PTUIUserDetails getUserDetailsForUserId(int userId) {
        return mapper.getUserDetailsById(userId);
    }

    public void updateUserLegalAgreement(PTUIUserDetails ptuiUserDetails) {
        ptuiUserDetails.setLastLegalAgreementDate(new Date());
        mapper.updatePTUIUserLegalAgreement(ptuiUserDetails);
    }

    public List<Integer> listUsersOfCompany(String inttraCompanyId) {
        return mapper.listUsersOfCompany(inttraCompanyId);
    }

    public void updateLastLoginDate(String loginName) {
        mapper.updateLastLoginDate(PTUIUserDetails.builder().loginName(loginName).lastAccess(new Date()).build());
    }

    public void incrementLoginFailCounter(String loginName) {
        mapper.incrementLoginFailCounter(loginName);
    }

    public void resetLoginFailCounter(String loginName) {
        mapper.resetLoginFailCounter(loginName);
    }
}

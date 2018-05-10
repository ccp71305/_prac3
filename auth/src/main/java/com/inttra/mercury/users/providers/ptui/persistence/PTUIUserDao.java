package com.inttra.mercury.users.providers.ptui.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;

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
        mapper.updatePTUIUserLegalAgreement(ptuiUserDetails);
    }
}

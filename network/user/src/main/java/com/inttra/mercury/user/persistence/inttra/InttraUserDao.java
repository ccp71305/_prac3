package com.inttra.mercury.user.persistence.inttra;

import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class InttraUserDao {

    private InttraUserMapper inttraUserMapper;

    @Inject
    public InttraUserDao(InttraUserMapper inttraUserMapper) {
        this.inttraUserMapper = inttraUserMapper;
    }

    public Long getUserGroupIdForCompany(String companyId) {
        return inttraUserMapper.getUserGroupIdForCompany(companyId);
    }
}

package com.inttra.mercury.networkparticipant.persistence.inttra;

import com.google.inject.Inject;
import com.inttra.mercury.networkparticipant.persistence.inttra.mapper.oracle.InttraUserMapper;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class InttraUserDao {

    private InttraUserMapper inttraUserMapper;

    @Inject
    public InttraUserDao(InttraUserMapper inttraUserMapper) {
        this.inttraUserMapper = inttraUserMapper;
    }

    public boolean doesUserPasswordExists(String password) {
        return inttraUserMapper.checkIfUserPasswordExists(password) > 0;
    }

    public Long getUserIdFromloginName(String loginName) {
        return inttraUserMapper.getUserIdByLoginName(loginName);
    }
}

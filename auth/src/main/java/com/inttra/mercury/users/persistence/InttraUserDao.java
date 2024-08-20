package com.inttra.mercury.users.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.users.model.InttraCurrentUser;
import com.inttra.mercury.users.persistence.mapper.oracle.InttraUserMapper;

import java.math.BigDecimal;

public class InttraUserDao {

    @Inject
    private InttraUserMapper mapper;

    public InttraCurrentUser createUser(InttraCurrentUser inttraCurrentUser) {
        mapper.createInttraUser(inttraCurrentUser);
        return mapper.getInttraUser(inttraCurrentUser.getCurrentUserId());
    }

    public BigDecimal getCurrentUserSequenceFromDB() {
        return mapper.getCurrentUserSequenceFromDB();
    }
}

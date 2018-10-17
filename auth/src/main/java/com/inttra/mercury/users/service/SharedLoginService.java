package com.inttra.mercury.users.service;

import javax.inject.Inject;
import com.inttra.mercury.auth.persistence.mapper.aurora.SharedLoginMapper;
import com.inttra.mercury.users.model.SharedLoginPreference;

public class SharedLoginService {
    private final SharedLoginMapper sharedLoginDao;

    @Inject
    public SharedLoginService(SharedLoginMapper argSharedLoginDao) {
        this.sharedLoginDao = argSharedLoginDao;
    }

    public void create(SharedLoginPreference preference){
        sharedLoginDao.insert(preference);
    }

    public void update(SharedLoginPreference preference){
        sharedLoginDao.update(preference);
    }


    public SharedLoginPreference select(int userId){
        return sharedLoginDao.getPreferenceByUserId(userId);
    }
}

package com.inttra.mercury.users.service;

import javax.inject.Inject;
import com.inttra.mercury.auth.persistence.mapper.aurora.UserProfilePreferencesMapper;
import com.inttra.mercury.users.model.UserProfilePreference;

public class UserProfilePreferencesService {
    private final UserProfilePreferencesMapper sharedLoginDao;

    @Inject
    public UserProfilePreferencesService(UserProfilePreferencesMapper argSharedLoginDao) {
        this.sharedLoginDao = argSharedLoginDao;
    }

    public void create(UserProfilePreference preference){
        sharedLoginDao.insert(preference);
    }

    public void update(UserProfilePreference preference){
        sharedLoginDao.update(preference);
    }


    public UserProfilePreference select(int userId){
        return sharedLoginDao.getPreferenceByUserId(userId);
    }
}

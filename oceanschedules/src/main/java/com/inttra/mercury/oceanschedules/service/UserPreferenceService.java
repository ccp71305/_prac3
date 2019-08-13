package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.persistence.userData.UserDataDao;
import com.inttra.mercury.oceanschedules.persistence.userData.model.UserPreference;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Optional;

@Singleton
@Slf4j
public class UserPreferenceService {

    private UserDataDao userDataDao;

    @Inject
    public UserPreferenceService(UserDataDao userDataDao) {
        this.userDataDao = userDataDao;
    }

    public Optional<UserPreference> getUserPreference(Integer userId) throws IOException {
        return userDataDao.selectUserPreference(userId);
    }

    public void saveUserPreference(UserPreference userPreference, Integer userId) throws IOException {
        userDataDao.insertOrUpdateUserPreference(userId, userPreference);
    }
}

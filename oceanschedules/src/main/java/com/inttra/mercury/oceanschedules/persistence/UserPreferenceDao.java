package com.inttra.mercury.oceanschedules.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.domain.ScheduleUserPreference;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.UserPreferenceMapper;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class UserPreferenceDao {

    private UserPreferenceMapper userPreferenceMapper;

    @Inject
    public UserPreferenceDao(UserPreferenceMapper userPreferenceMapper) {
        this.userPreferenceMapper = userPreferenceMapper;
    }

    public ScheduleUserPreference select(Integer userId) {
        return userPreferenceMapper.select(userId);
    }

    public void insertOrUpdate(ScheduleUserPreference scheduleUserPreference) {
        userPreferenceMapper.insertOrUpdate(scheduleUserPreference);
    }

    public void delete(Integer userId) {
        userPreferenceMapper.delete(userId);
    }
}

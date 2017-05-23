package com.inttra.mercury.oceanschedules.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.domain.ScheduleUserPreference;
import com.inttra.mercury.oceanschedules.persistence.UserPreferenceDao;
import com.inttra.mercury.oceanschedules.rto.UserPreference;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Optional;

@Singleton
@Slf4j
public class UserPreferenceService {

    private UserPreferenceDao userPreferenceDao;

    @Inject
    public UserPreferenceService(UserPreferenceDao userPreferenceDao) {
        this.userPreferenceDao = userPreferenceDao;
    }

    public Optional<UserPreference> getUserPreference(Integer userId) throws IOException {
        ScheduleUserPreference userPreferenceJson = userPreferenceDao.select(userId);
        if (userPreferenceJson != null) {
            String json = userPreferenceJson.getUserPreferenceJson();
            ObjectMapper mapper = new ObjectMapper();
            return Optional.of(mapper.readValue(json, UserPreference.class));
        }
        return Optional.empty();

    }

    public void saveUserPreference(UserPreference userPreference, Integer userId) throws JsonProcessingException {
        // convert to json
        ObjectMapper jsonMapper = new ObjectMapper();
        String json = jsonMapper.writeValueAsString(userPreference);
        log.debug("The user preference json: {}", json);

        userPreferenceDao.insertOrUpdate(ScheduleUserPreference.builder()
                .userId(userId)
                .userPreferenceJson(json)
                .build());
    }
}

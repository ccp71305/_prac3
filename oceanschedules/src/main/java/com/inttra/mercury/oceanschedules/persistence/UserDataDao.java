package com.inttra.mercury.oceanschedules.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.domain.ScheduleUserData;
import com.inttra.mercury.oceanschedules.domain.UserDataType;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.UserDataMapper;
import com.inttra.mercury.oceanschedules.rto.LocationSearch;
import com.inttra.mercury.oceanschedules.rto.UserPreference;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Singleton
@Slf4j
public class UserDataDao {

    private UserDataMapper userDataMapper;

    @Inject
    public UserDataDao(UserDataMapper userDataMapper) {
        this.userDataMapper = userDataMapper;
    }

    public List<LocationSearch> selectRecentSearch(Integer userId) throws IOException {
        ScheduleUserData scheduleUserData = userDataMapper.select(userId, UserDataType.RECENT_SEARCH);
        if (scheduleUserData != null) {
            String json = scheduleUserData.getContent();
            ObjectMapper mapper = new ObjectMapper();
            CollectionType collectionType = TypeFactory.defaultInstance().constructCollectionType(List.class, LocationSearch.class);
            return mapper.readValue(json, collectionType);
        }
        return Collections.emptyList();
    }

    public Optional<UserPreference> selectUserPreference(Integer userId) throws IOException {
        ScheduleUserData scheduleUserData = userDataMapper.select(userId, UserDataType.PREFERENCE);
        if (scheduleUserData != null) {
            String json = scheduleUserData.getContent();
            ObjectMapper mapper = new ObjectMapper();
            return Optional.of(mapper.readValue(json, UserPreference.class));
        }
        return Optional.empty();
    }

    public void insertOrUpdateRecentSearch(Integer userId, List<LocationSearch> recentSearches) throws IOException {
        ObjectMapper jsonMapper = new ObjectMapper();
        String json = jsonMapper.writeValueAsString(recentSearches);
        log.debug("The recent location json: {}", json);
        userDataMapper.insertOrUpdate(ScheduleUserData.builder()
                .userId(userId)
                .userDataType(UserDataType.RECENT_SEARCH)
                .content(json)
                .build());
    }

    public void insertOrUpdateUserPreference(Integer userId, UserPreference userPreference) throws IOException {
        ObjectMapper jsonMapper = new ObjectMapper();
        String json = jsonMapper.writeValueAsString(userPreference);
        log.debug("The recent location json: {}", json);
        userDataMapper.insertOrUpdate(ScheduleUserData.builder()
                .userId(userId)
                .userDataType(UserDataType.PREFERENCE)
                .content(json)
                .build());
    }

    public void delete(Integer userId, UserDataType userDataType) {
        userDataMapper.delete(userId, userDataType);
    }

}



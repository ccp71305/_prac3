package com.inttra.mercury.oceanschedules.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.domain.ScheduleUserData;
import com.inttra.mercury.oceanschedules.domain.UserDataType;
import com.inttra.mercury.oceanschedules.persistence.UserDataDao;
import com.inttra.mercury.oceanschedules.rto.LocationSearch;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class RecentSearchService {

    private static final int MAX_RESULT_SIZE = 12;

    private UserDataDao userDataDao;

    @Inject
    public RecentSearchService(UserDataDao userDataDao) {
        this.userDataDao = userDataDao;
    }

    @Transactional
    public void saveRecentLocationSearch(LocationSearch inputLocationSearch, Integer userId) throws IOException {
        log.debug("save location search: {}", inputLocationSearch);
        List<LocationSearch> recentSearches = userDataDao.selectRecentSearch(userId);

        // remove duplicate and append to the end
        recentSearches = recentSearches.stream()
                .filter(e -> !inputLocationSearch.equals(e))
                .collect(Collectors.toList());
        recentSearches.add(inputLocationSearch);

        // skip first few if have more than 12
        int skipped = Math.max(0, recentSearches.size() - MAX_RESULT_SIZE);
        recentSearches = recentSearches.stream().skip(skipped).collect(Collectors.toList());
        userDataDao.insertOrUpdateRecentSearch(userId, recentSearches);
    }

    public List<LocationSearch> getRecentSearch(Integer userId) throws IOException {
        return Lists.reverse(userDataDao.selectRecentSearch(userId));
    }
}

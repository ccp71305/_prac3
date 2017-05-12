package com.inttra.mercury.oceanschedules.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.domain.ScheduleRecentSearchJson;
import com.inttra.mercury.oceanschedules.domain.SearchType;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.RecentSearchMapper;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class RecentSearchDao {

    private RecentSearchMapper recentSearchMapper;

    @Inject
    public RecentSearchDao(RecentSearchMapper recentSearchMapper) {
        this.recentSearchMapper = recentSearchMapper;
    }

    public ScheduleRecentSearchJson select(Integer userId, SearchType searchType) {
        return recentSearchMapper.select(userId, searchType);
    }

    public void insertOrUpdate(ScheduleRecentSearchJson recentLocationSearch) {
        recentSearchMapper.insertOrUpdate(recentLocationSearch);
    }

    public void delete(Integer userId, SearchType searchType) {
        recentSearchMapper.delete(userId, searchType);
    }

}



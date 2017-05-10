package com.inttra.mercury.oceanschedules.persistence;

import com.inttra.mercury.oceanschedules.domain.SearchType;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.RecentSearchMapper;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RecentSearchDaoTest {

    private RecentSearchDao recentSearchDao;
    private RecentSearchMapper mockedRecentSearchMapper;

    @Before
    public void before() {
        mockedRecentSearchMapper = mock(RecentSearchMapper.class);
        recentSearchDao = new RecentSearchDao(mockedRecentSearchMapper);
    }

    @Test
    public void getRecentSearchJson() {
        // no exception happens
        when(mockedRecentSearchMapper.selectRecentSearch(1, SearchType.ByLocation)).thenReturn(null);
        recentSearchDao.getRecentSearchJson(1, SearchType.ByLocation);
    }

}

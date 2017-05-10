package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.domain.ScheduleRecentSearchJson;
import com.inttra.mercury.oceanschedules.domain.SearchType;
import com.inttra.mercury.oceanschedules.persistence.RecentSearchDao;
import lombok.val;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Created by xwa001 on 5/10/2017.
 */
public class RecentSearchServiceTest {

    private RecentSearchService recentSearchService;
    private RecentSearchDao mockedRecentSearchDao;

    @Before
    public void setUp() throws Exception {
        mockedRecentSearchDao = mock(RecentSearchDao.class);
        recentSearchService = new RecentSearchService(mockedRecentSearchDao);
    }

    @Test
    public void saveRecentLocationSearch() throws Exception {
    }

    @Test
    public void getRecentSearch() throws Exception {

        // no exception when no record found
        when(mockedRecentSearchDao.getRecentSearchJson(1, SearchType.ByLocation))
                .thenReturn(null);
        recentSearchService.getRecentSearch(1, SearchType.ByLocation);

        // deserialize json array
        when(mockedRecentSearchDao.getRecentSearchJson(1, SearchType.ByLocation))
                .thenReturn(ScheduleRecentSearchJson.builder()
                        .id(1L)
                        .userId(1)
                        .searchType(SearchType.ByLocation)
                        .recentSearchJson("[]")
                        .build()
                );
        val result = recentSearchService.getRecentSearch(1, SearchType.ByLocation);
        assert (result.isEmpty());
    }

}
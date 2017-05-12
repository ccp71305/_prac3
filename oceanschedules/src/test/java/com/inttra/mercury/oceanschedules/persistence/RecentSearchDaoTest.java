package com.inttra.mercury.oceanschedules.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.oceanschedules.domain.ScheduleRecentSearchJson;
import com.inttra.mercury.oceanschedules.domain.SearchType;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.RecentSearchMapper;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Collections;

@Category(IntegrationTest.class)
public class RecentSearchDaoTest {

    private static RecentSearchDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(RecentSearchMapper.class),
            Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(RecentSearchDao.class);
        persistenceLayer.delete(1000, SearchType.ByLocation);
    }

    @AfterClass
    public static void after() {
        persistenceLayer.delete(1000, SearchType.ByLocation);
    }

    @Test
    public void selectEmpty() throws Exception {
        ScheduleRecentSearchJson scheduleRecentSearchJson = persistenceLayer.select(1000, SearchType.ByLocation);
        assert (scheduleRecentSearchJson == null);
    }

    @Test
    public void insertOrUpdate() throws Exception {

        String testJson = "[{\"origin\":\"Washington, United States\",\"destination\":\"Yantian, China\",\"startDate\":null,\"weeksOut\":7,\"searchByType\":\"ByDepartureDate\",\"originPort\":\"USSEA\",\"destinationPort\":\"CNYTN\",\"carriers\":[\"Alliance Name\",\"Maersk Line\"],\"services\":null,\"updateTimestamp\":1494522179989,\"directSearchesOnly\":true}]";
        persistenceLayer.insertOrUpdate(
                ScheduleRecentSearchJson.builder()
                        .userId(1000)
                        .searchType(SearchType.ByLocation)
                        .recentSearchJson(testJson)
                        .build()
        );

        ScheduleRecentSearchJson scheduleRecentSearchJson = persistenceLayer.select(1000, SearchType.ByLocation);
        assert (scheduleRecentSearchJson != null);
        assert (scheduleRecentSearchJson.getUserId() == 1000);
        assert (scheduleRecentSearchJson.getRecentSearchJson().equals(testJson));
        assert (scheduleRecentSearchJson.getSearchType() == SearchType.ByLocation);
    }

}
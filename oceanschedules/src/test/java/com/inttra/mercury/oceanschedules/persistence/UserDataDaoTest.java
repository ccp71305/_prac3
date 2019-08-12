package com.inttra.mercury.oceanschedules.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.oceanschedules.persistence.userData.UserDataDao;
import com.inttra.mercury.oceanschedules.util.UserDataType;
import com.inttra.mercury.oceanschedules.persistence.userData.UserDataMapper;
import com.inttra.mercury.oceanschedules.persistence.userData.model.LocationSearch;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.*;

@Category(IntegrationTest.class)
public class UserDataDaoTest {

    private static UserDataDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(UserDataMapper.class),
            Collections.emptyList(),
            ServiceName.OS
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(UserDataDao.class);
        persistenceLayer.delete(1000, UserDataType.RECENT_SEARCH);
    }

    @AfterClass
    public static void after() {
        persistenceLayer.delete(1000, UserDataType.RECENT_SEARCH);
    }

    @Test
    public void selectEmpty() throws Exception {
        List<LocationSearch> locationSearches = persistenceLayer.selectRecentSearch(1000);
        assert (locationSearches.isEmpty());
    }

    @Test
    public void insertOrUpdate() throws Exception {

        List<LocationSearch> list = new ArrayList<>();
        list.add(LocationSearch.builder()
                .origin("Washington, United States")
                .destination("Yantian, China")
                .weeksOut(7)
                .searchDateType(SearchDateType.ByDepartureDate)
                .originPort("USSEA")
                .destinationPort("CNYTN")
                .scacs(new HashSet<>(Arrays.asList("maek")))
                .updateTimestamp(new Date(1494522179989L))
                .directOnly(true)
                .build());

        persistenceLayer.insertOrUpdateRecentSearch(1000, list);

        List<LocationSearch> result = persistenceLayer.selectRecentSearch(1000);
        assert (!result.isEmpty());
        assert ("Yantian, China".equals(result.get(0).getDestination()));
    }

}
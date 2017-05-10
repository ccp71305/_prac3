package com.inttra.mercury.oceanschedules.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
import java.util.Collections;

@Category(IntegrationTest.class)
public class RecentSearchDaoTest {

    private static RecentSearchDao recentSearchDao;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(RecentSearchDao.class),
            Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        recentSearchDao = databaseRule.getInstance(RecentSearchDao.class);
    }

    @AfterClass
    public static void after() {
    }


    @Test
    public void addRecentSearch() throws IOException, ParseException {
    }
}

package com.inttra.mercury.statuseventcode.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.statuseventcode.persistence.mapper.aurora.StatusEventCodeMapper;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Collections;

import static org.junit.Assert.assertEquals;

@Category(IntegrationTest.class)
public class StatusEventCodeDaoTest {

    private static StatusEventCodeDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(StatusEventCodeMapper.class),
            Collections.emptyList(),
            ServiceName.REFERENCE_DATA
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(StatusEventCodeDao.class);
    }

    @Test
    public void getAllStatusEventCodes() throws Exception {
        int statusEventCodeCount = persistenceLayer.getStatusEventCodes(null, null, null).size();
        assertEquals(175, statusEventCodeCount);
    }

}
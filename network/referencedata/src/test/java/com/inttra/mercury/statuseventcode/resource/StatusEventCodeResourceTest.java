package com.inttra.mercury.statuseventcode.resource;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.statuseventcode.persistence.mapper.aurora.StatusEventCodeMapper;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Collections;

@Category(IntegrationTest.class)
public class StatusEventCodeResourceTest {
    private static StatusEventCodeResource instance;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(StatusEventCodeMapper.class),
            Collections.emptyList(),
            ServiceName.REFERENCE_DATA
    );

    @BeforeClass
    public static void before() {
        instance = databaseRule.getInstance(StatusEventCodeResource.class);
    }

    @Test
    public void getStatusEventCodeByCode() throws Exception {
        Assert.assertEquals(1, instance.getStatEventCodes("A", null, null).size());
    }

    @Test
    public void getStatusEventCodeByClassifier() throws Exception {
        Assert.assertEquals(16, instance.getStatEventCodes(null, "EST", null).size());
    }

    @Test
    public void getStatusEventCodeByDescription() throws Exception {
        Assert.assertEquals(1, instance.getStatEventCodes(null, null, "Rail Departure").size());
    }

}
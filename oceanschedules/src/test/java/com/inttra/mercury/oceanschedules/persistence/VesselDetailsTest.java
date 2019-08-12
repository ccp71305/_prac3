package com.inttra.mercury.oceanschedules.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.oceanschedules.persistence.vesselDetails.model.ScheduleVesselDetails;
import com.inttra.mercury.oceanschedules.persistence.vesselDetails.ScheduleVesselDetailsMapper;
import com.inttra.mercury.oceanschedules.persistence.vesselDetails.ScheduleVesselDetailsDao;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.*;

import static org.junit.Assert.assertFalse;

@Category(IntegrationTest.class)
public class VesselDetailsTest {

    private static ScheduleVesselDetailsDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(ScheduleVesselDetailsMapper.class),
            Collections.emptyList(),
            ServiceName.OS
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(ScheduleVesselDetailsDao.class);
    }

    @Test
    public void selectEmpty() throws Exception {
        Optional<ScheduleVesselDetails> vessel = persistenceLayer.selectVessel("abc");
        assertFalse (vessel.isPresent());
    }

}
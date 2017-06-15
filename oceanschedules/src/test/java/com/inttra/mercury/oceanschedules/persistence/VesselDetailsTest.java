package com.inttra.mercury.oceanschedules.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.oceanschedules.domain.ScheduleVesselDetails;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.VesselDetailsMapper;
import com.inttra.mercury.oceanschedules.rto.VesselDetails;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.*;

@Category(IntegrationTest.class)
public class VesselDetailsTest {

    private static VesselDetailsDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(VesselDetailsMapper.class),
            Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(VesselDetailsDao.class);
    }

    @Test
    public void selectEmpty() throws Exception {
        Optional<ScheduleVesselDetails> vessel = persistenceLayer.selectVessel("abc");
        assert (vessel.isPresent() == false);
    }

}
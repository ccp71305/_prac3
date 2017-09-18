package com.inttra.mercury.carrierservice;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceMapper;
import com.inttra.mercury.db.migration.ServiceName;
import org.junit.ClassRule;

import java.util.Arrays;
import java.util.Collections;

public class CarrierServiceDaoTest {
    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(CarrierServiceMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );
}

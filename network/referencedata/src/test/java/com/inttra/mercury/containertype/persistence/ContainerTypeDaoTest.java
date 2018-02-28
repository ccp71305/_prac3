package com.inttra.mercury.containertype.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.containertype.persistence.mapper.aurora.ContainerTypeMapper;
import com.inttra.mercury.db.migration.ServiceName;
import org.junit.*;

import java.util.ArrayList;
import java.util.Collections;

import static org.junit.Assert.*;

public class ContainerTypeDaoTest {

    private static ContainerTypeDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(ContainerTypeMapper.class),
            Collections.emptyList(),
            ServiceName.REFERENCE_DATA
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(ContainerTypeDao.class);
    }

    @Test
    public void getAllContainerTypes() throws Exception {
        System.out.println(persistenceLayer.getAllContainerTypes().size());
    }

}
package com.inttra.mercury.containertype.resources;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.containertype.persistence.ContainerTypeDao;
import com.inttra.mercury.containertype.persistence.mapper.aurora.ContainerTypeMapper;
import com.inttra.mercury.db.migration.ServiceName;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

public class ContainerTypeResourceTest {

    private static ContainerTypeResource instance;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(ContainerTypeMapper.class),
            Collections.emptyList(),
            ServiceName.REFERENCE_DATA
    );

    @BeforeClass
    public static void before() {
        instance = databaseRule.getInstance(ContainerTypeResource.class);
    }

    @Test
    public void getAllContainerTypes() throws Exception {
        System.out.println(instance.getAllContainerTypes().size());
        System.out.println(instance.getAllContainerTypes().get(0).toString());
    }

}
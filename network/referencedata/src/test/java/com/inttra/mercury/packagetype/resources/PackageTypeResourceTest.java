package com.inttra.mercury.packagetype.resources;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.PackageTypeMapper;
import com.inttra.mercury.packagetype.resources.PackageTypeResource;
import com.inttra.mercury.db.migration.ServiceName;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

public class PackageTypeResourceTest {

    private static PackageTypeResource instance;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(PackageTypeMapper.class),
            Collections.emptyList(),
            ServiceName.REFERENCE_DATA
    );

    @BeforeClass
    public static void before() {
        instance = databaseRule.getInstance(PackageTypeResource.class);
    }

    @Test
    public void getAllpackageTypes() throws Exception {
        System.out.println(instance.getAllPackageTypes().size());
        System.out.println(instance.getAllPackageTypes().get(0).toString());
    }

}
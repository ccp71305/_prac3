package com.inttra.mercury.packagetype.resources;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.model.Status;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.PackageTypeMapper;
import com.inttra.mercury.db.migration.ServiceName;
import com.vividsolutions.jts.util.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Collections;

import static org.junit.Assert.*;

@Category(IntegrationTest.class)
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
    public void getPackageTypesByStandardName() throws Exception {
        Assert.equals(1, instance.getPackageTypes("Aerosol", null, null, null, null, null).size());
    }

    @Test
    public void getPackageTypesByShortName() throws Exception {
        Assert.equals(1, instance.getPackageTypes(null, "Aerosol", null, null, null, null).size());
    }
    @Test
    public void getPackageTypesByEdifactCode() throws Exception {
        Assert.equals(1, instance.getPackageTypes(null, null, "AE", null, null, null).size());
    }

    @Test
    public void getPackageTypesByX12Code() throws Exception {
        Assert.equals(1, instance.getPackageTypes(null, null, null, "AMM", null, null).size());
    }

    @Test
    public void getPackageTypesByXMLCode() throws Exception {
        Assert.equals(1, instance.getPackageTypes(null, null, null, null, "AMM", null).size());
    }

    @Test
    public void getPackageTypesByStatus() throws Exception {
        Assert.equals(460, instance.getPackageTypes(null, null, null, null, null, Status.active).size());
    }

}
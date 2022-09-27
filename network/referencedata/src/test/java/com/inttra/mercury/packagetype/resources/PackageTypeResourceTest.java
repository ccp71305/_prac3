package com.inttra.mercury.packagetype.resources;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.dgs.persistence.mapper.aurora.DGSMapper;
import com.inttra.mercury.model.Status;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.DGSPackageTypeMapper;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.PackageTypeMapper;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;

@Category(IntegrationTest.class)
public class PackageTypeResourceTest {

    private static PackageTypeResource instance;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(DGSMapper.class,PackageTypeMapper.class, DGSPackageTypeMapper.class),
            Collections.emptyList(),
            ServiceName.REFERENCE_DATA
    );

    @BeforeClass
    public static void before() {
        instance = databaseRule.getInstance(PackageTypeResource.class);
    }

    @Test
    public void getPackageTypesByStandardName() throws Exception {
        Assert.assertEquals(1, instance.getPackageTypes("Aerosol", null, null, null, null, null).size());
    }

    @Test
    public void getPackageTypesByShortName() throws Exception {
        Assert.assertEquals(1, instance.getPackageTypes(null, "Aerosol", null, null, null, null).size());
    }
    @Test
    public void getPackageTypesByEdifactCode() throws Exception {
        Assert.assertEquals(1, instance.getPackageTypes(null, null, "AE", null, null, null).size());
    }

    @Test
    public void getPackageTypesByX12Code() throws Exception {
        Assert.assertEquals(1, instance.getPackageTypes(null, null, null, "AMM", null, null).size());
    }

    @Test
    public void getPackageTypesByXMLCode() throws Exception {
        Assert.assertEquals(1, instance.getPackageTypes(null, null, null, null, "AMM", null).size());
    }

    @Test
    public void getPackageTypesByStatus() throws Exception {
        Assert.assertEquals(472, instance.getPackageTypes(null, null, null, null, null, Status.active).size());
    }

}
package com.inttra.mercury.packagetype.resources;

import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.model.Status;
import com.inttra.mercury.referencedata.base.ReferenceDataIntegrationTestBase;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

@Category(IntegrationTest.class)
public class PackageTypeResourceTest extends ReferenceDataIntegrationTestBase {

    private static PackageTypeResource instance;

    @BeforeClass
    public static void before() {
        instance = getInstance(PackageTypeResource.class);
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
package com.inttra.mercury.containertype.resources;

import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.referencedata.base.ReferenceDataIntegrationTestBase;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import static org.junit.Assert.assertEquals;

@Category(IntegrationTest.class)
public class ContainerTypeResourceTest extends ReferenceDataIntegrationTestBase {

    private static ContainerTypeResource instance;

    @BeforeClass
    public static void before() {
        instance = getInstance(ContainerTypeResource.class);
    }

    @Test
    public void GetContainerTypeByTypeCode() throws Exception {
        assertEquals(1, instance.getContainerTypes("20A0", null, null, null, false).size());
    }

    @Test
    public void GetContainerTypeByGroupCode() throws Exception {
        assertEquals(2, instance.getContainerTypes(null, "20AS", null, null, false).size());
    }

    @Test
    public void GetContainerTypeByTypeCategory() throws Exception {
        assertEquals(2300, instance.getContainerTypes(null, null, "Not Controlled", null, false).size());
    }

    @Test
    public void GetContainerTypeByDescription() throws Exception {
        assertEquals(49, instance.getContainerTypes(null, null, null, "Air/Surface Container", false).size());
    }

    @Test
    public void GetContainerTypeByDisplayFlag() throws Exception {
        assertEquals(66, instance.getContainerTypes(null, null, null, null, true).size());
    }

    @Test
    public void GetContainerTypeByStatus() throws Exception {
        assertEquals(3028, instance.getContainerTypes(null, null, null, null, false).size());
    }

}

package com.inttra.mercury.statuseventcode.resource;

import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.referencedata.base.ReferenceDataIntegrationTestBase;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

@Category(IntegrationTest.class)
public class StatusEventCodeResourceTest extends ReferenceDataIntegrationTestBase {
    private static StatusEventCodeResource instance;

    @BeforeClass
    public static void before() {
        instance = getInstance(StatusEventCodeResource.class);
    }

    @Test
    public void getStatusEventCodeByCode() throws Exception {
        Assert.assertEquals(1, instance.getStatEventCodes("A", null, null).size());
    }

    @Test
    public void getStatusEventCodeByClassifier() throws Exception {
        Assert.assertEquals(16, instance.getStatEventCodes(null, "EST", null).size());
    }

    @Test
    public void getStatusEventCodeByDescription() throws Exception {
        Assert.assertEquals(1, instance.getStatEventCodes(null, null, "Rail Departure").size());
    }

}
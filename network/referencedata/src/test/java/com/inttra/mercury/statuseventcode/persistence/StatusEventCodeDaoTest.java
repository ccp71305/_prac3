package com.inttra.mercury.statuseventcode.persistence;

import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.referencedata.base.ReferenceDataIntegrationTestBase;
import com.inttra.mercury.statuseventcode.service.StatusEventCodeService;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import static org.junit.Assert.assertEquals;

@Category(IntegrationTest.class)
public class StatusEventCodeDaoTest extends ReferenceDataIntegrationTestBase {

    private static StatusEventCodeService persistenceLayer;

    @BeforeClass
    public static void before() {
        persistenceLayer = getInstance(StatusEventCodeService.class);
    }

    @Test
    public void getAllStatusEventCodes() throws Exception {
        int statusEventCodeCount = persistenceLayer.getStatusEventCodes(null, null, null).size();
        assertEquals(191, statusEventCodeCount);
    }

}
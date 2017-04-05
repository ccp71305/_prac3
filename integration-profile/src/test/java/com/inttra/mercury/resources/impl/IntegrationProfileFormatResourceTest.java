package com.inttra.mercury.resources.impl;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormatAttribute;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormats;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.persistence.IIntegrationProfileFormatDao;
import com.inttra.mercury.persistence.impl.IntegrationProfileDaoImpl;
import com.inttra.mercury.persistence.impl.IntegrationProfileFormatDaoImpl;
import com.inttra.mercury.resources.IIntegrationProfileFormatResource;
import com.inttra.mercury.resources.IIntegrationProfileResource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test for Network Participant Resource
 */
public class IntegrationProfileFormatResourceTest {

    @Mock
    private static IIntegrationProfileFormatDao integrationProfileFormatDao = mock(IntegrationProfileFormatDaoImpl.class);
    private static IIntegrationProfileFormatResource resource;

    private static IntegrationProfileFormat expectedIntegrationProfileFormatResult = null;
    private static IntegrationProfileFormat expectedUpdateIntegrationProfileFormatResult = null;
    private static List<IntegrationProfileFormat> expectedIntegrationProfileFormatList = null;

    @Before
    public void setUp() throws Exception {
        resource = new IntegrationProfileFormatResource(integrationProfileFormatDao);

        expectedIntegrationProfileFormatResult = new IntegrationProfileFormat();
        expectedIntegrationProfileFormatResult.setIntegrationProfileFormatId(4);
        expectedIntegrationProfileFormatResult.setIntegrationProfileId(6);
        expectedIntegrationProfileFormatResult.setFormatId(2);
        expectedIntegrationProfileFormatResult.setTransformer("APISimple");
        expectedIntegrationProfileFormatResult.setActive(true);
        expectedIntegrationProfileFormatResult.setCreatedDateUtc(new Date());
        expectedIntegrationProfileFormatResult.setCreatedBy("100");
        expectedIntegrationProfileFormatResult.setLastModifiedByDateUtc(new Date());
        expectedIntegrationProfileFormatResult.setLastModifiedBy("100");

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute = new IntegrationProfileFormatAttribute();
        integrationProfileFormatAttribute.setCode("FTP_ID");
        integrationProfileFormatAttribute.setValue("TestInsert");
        integrationProfileFormatAttribute.setCreatedDateUtc(new Date());
        integrationProfileFormatAttribute.setCreatedBy("100");
        integrationProfileFormatAttribute.setLastModifiedByDateUtc(new Date());
        integrationProfileFormatAttribute.setLastModifiedBy("100");

        List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes = new ArrayList<>();
        integrationProfileFormatAttributes.add(integrationProfileFormatAttribute);

        expectedIntegrationProfileFormatResult.setIntegrationProfileFormatAttributes(integrationProfileFormatAttributes);

        expectedUpdateIntegrationProfileFormatResult = new IntegrationProfileFormat();
        expectedUpdateIntegrationProfileFormatResult.setIntegrationProfileFormatId(10);
        expectedUpdateIntegrationProfileFormatResult.setIntegrationProfileId(6);
        expectedUpdateIntegrationProfileFormatResult.setFormatId(2);
        expectedUpdateIntegrationProfileFormatResult.setTransformer("APISimpleUpdate");
        expectedUpdateIntegrationProfileFormatResult.setActive(true);
        expectedUpdateIntegrationProfileFormatResult.setCreatedDateUtc(new Date());
        expectedUpdateIntegrationProfileFormatResult.setCreatedBy("100");
        expectedUpdateIntegrationProfileFormatResult.setLastModifiedByDateUtc(new Date());
        expectedUpdateIntegrationProfileFormatResult.setLastModifiedBy("100");

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute1 = new IntegrationProfileFormatAttribute();
        integrationProfileFormatAttribute1.setCode("FTP_ID");
        integrationProfileFormatAttribute1.setValue("TestInsert");
        integrationProfileFormatAttribute1.setCreatedDateUtc(new Date());
        integrationProfileFormatAttribute1.setCreatedBy("100");
        integrationProfileFormatAttribute1.setLastModifiedByDateUtc(new Date());
        integrationProfileFormatAttribute1.setLastModifiedBy("100");

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute2 = new IntegrationProfileFormatAttribute();
        integrationProfileFormatAttribute2.setIntegrationProfileFormatAttributeId(7);
        integrationProfileFormatAttribute2.setCode("FTP_ID");
        integrationProfileFormatAttribute2.setValue("TestInsertUpdate");
        integrationProfileFormatAttribute2.setCreatedDateUtc(new Date());
        integrationProfileFormatAttribute2.setCreatedBy("100");
        integrationProfileFormatAttribute2.setLastModifiedByDateUtc(new Date());
        integrationProfileFormatAttribute2.setLastModifiedBy("100");

        List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes1 = new ArrayList<>();
        integrationProfileFormatAttributes1.add(integrationProfileFormatAttribute1);
        integrationProfileFormatAttributes1.add(integrationProfileFormatAttribute2);

        expectedUpdateIntegrationProfileFormatResult.setIntegrationProfileFormatAttributes(integrationProfileFormatAttributes1);

        expectedIntegrationProfileFormatList = new ArrayList<>();
        expectedIntegrationProfileFormatList.add(expectedIntegrationProfileFormatResult);
        expectedIntegrationProfileFormatList.add(expectedUpdateIntegrationProfileFormatResult);

    }

    @Test
    public void getIntegrationProfileFormatById() throws Exception {
        when(integrationProfileFormatDao.getIntegrationProfileFormatById(4)).thenReturn(expectedIntegrationProfileFormatResult);
        IntegrationProfileFormat integrationProfileFormat = resource.getIntegrationProfileFormatById(4);
        assertEquals(expectedIntegrationProfileFormatResult.getIntegrationProfileFormatId(), integrationProfileFormat.getIntegrationProfileFormatId());
    }

    @Test
    public void getIntegrationProfileFormat() throws Exception {
        when(integrationProfileFormatDao.getAllIntegrationProfileFormats()).thenReturn(expectedIntegrationProfileFormatList);
        IntegrationProfileFormats integrationProfileFormats = resource.getIntegrationProfileFormat(0, 0, null, null, null, null);
        assertTrue(2 == integrationProfileFormats.getIntegrationProfileFormats().size());
    }

    @Test
    public void addIntegrationProfileFormat() throws Exception {
        when(integrationProfileFormatDao.addIntegrationProfileFormat(expectedIntegrationProfileFormatResult)).thenReturn(expectedIntegrationProfileFormatResult);
        IntegrationProfileFormat integrationProfileFormat = resource.addIntegrationProfileFormat(expectedIntegrationProfileFormatResult);
        assertEquals(expectedIntegrationProfileFormatResult.getIntegrationProfileFormatId(), integrationProfileFormat.getIntegrationProfileFormatId());
    }

    @Test
    public void updateIntegrationProfileFormat() throws Exception {
        when(integrationProfileFormatDao.updateIntegrationProfileFormat(expectedUpdateIntegrationProfileFormatResult)).thenReturn(expectedUpdateIntegrationProfileFormatResult);
        IntegrationProfileFormat integrationProfileFormat = resource.updateIntegrationProfileFormat(expectedUpdateIntegrationProfileFormatResult, 10);
        assertTrue(2 == integrationProfileFormat.getIntegrationProfileFormatAttributes().size());
    }

    @Test
    public void searchIntegrationProfileFormat() throws Exception {
        //TODO: Implement Test
    }

    @Test
    public void deleteIntegrationProfileFormat() throws Exception {
        resource.deleteIntegrationProfileFormat(10);
    }
}
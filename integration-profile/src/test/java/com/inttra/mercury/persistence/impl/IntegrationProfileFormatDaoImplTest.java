package com.inttra.mercury.persistence.impl;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisJDBCTransact;
import com.inttra.mercury.connectors.db.aurora.client.IAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.client.LocalAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.transact.Transact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactJavaImpl;
import com.inttra.mercury.model.aurora.builder.integrationprofile.IntegrationProfileFormatJDBCTransact;
import com.inttra.mercury.model.aurora.builder.integrationprofile.IntegrationProfileFormatMapper;
import com.inttra.mercury.model.aurora.builder.integrationprofile.IntegrationProfileMapper;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormatAttribute;
import com.inttra.mercury.persistence.IntegrationProfileDaoImpl;
import com.inttra.mercury.persistence.IntegrationProfileFormatDaoImpl;
import com.inttra.mercury.resources.IntegrationProfileFormatResource;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.mockito.Mock;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Created by rnd001 on 3/28/2017.
 */
public class IntegrationProfileFormatDaoImplTest {

    private static IntegrationProfileFormatDaoImpl persistenceLayer;

    private static IntegrationProfileFormat expectedIntegrationProfileFormatResult = null;
    private static IntegrationProfileFormat expectedUpdateIntegrationProfileFormatResult = null;
    private static List<IntegrationProfileFormat> expectedIntegrationProfileFormatList = null;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(IntegrationProfileFormatMapper.class, IntegrationProfileMapper.class),
            Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(IntegrationProfileFormatDaoImpl.class);

        IntegrationProfile integrationProfile = new IntegrationProfile();
        integrationProfile.setNetworkParticipantId("0d1fef1f-fd9e-4cbb-a7e6-e7afe9efdf63");

        integrationProfile.setName("APISimple Test Update");
        integrationProfile.setIntegrationProtocolCode("APISimple");
        integrationProfile.setStatus("Active");
        integrationProfile.setCreatedDateUtc(new Date());
        integrationProfile.setCreatedBy("100");
        integrationProfile.setLastModifiedByDateUtc(new Date());
        integrationProfile.setLastModifiedBy("100");

        IntegrationProfileAttribute integrationProfileAttribute1 = new IntegrationProfileAttribute();
        integrationProfileAttribute1.setCode("FTP_ID");
        integrationProfileAttribute1.setValue("TestInsert");
        integrationProfileAttribute1.setCreatedDateUtc(new Date());
        integrationProfileAttribute1.setCreatedBy("100");
        integrationProfileAttribute1.setLastModifiedByDateUtc(new Date());
        integrationProfileAttribute1.setLastModifiedBy("100");

        List<IntegrationProfileAttribute> integrationProfileAttributes = new ArrayList<>();
        integrationProfileAttributes.add(integrationProfileAttribute1);

        IntegrationProfileDaoImpl integrationProfileDao = databaseRule.getInstance(IntegrationProfileDaoImpl.class);
        integrationProfile = integrationProfileDao.addIntegrationProfile(integrationProfile);

        expectedIntegrationProfileFormatResult = new IntegrationProfileFormat();
        //expectedIntegrationProfileFormatResult.setIntegrationProfileFormatId(4);
        expectedIntegrationProfileFormatResult.setIntegrationProfileId(integrationProfile.getIntegrationProfileId());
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
        //expectedUpdateIntegrationProfileFormatResult.setIntegrationProfileFormatId(10);
        expectedUpdateIntegrationProfileFormatResult.setIntegrationProfileId(integrationProfile.getIntegrationProfileId());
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
    public void addIntegrationProfileFormat() throws Exception {
        IntegrationProfileFormat integrationProfile1 = persistenceLayer.addIntegrationProfileFormat(expectedIntegrationProfileFormatResult);

        assertEquals(expectedIntegrationProfileFormatResult.getIntegrationProfileId(), integrationProfile1.getIntegrationProfileId());
        assertEquals(expectedIntegrationProfileFormatResult.isActive(), integrationProfile1.isActive());
        assertNotNull(integrationProfile1.getIntegrationProfileFormatId());
    }

    @Test
    public void getIntegrationProfileFormatById() throws Exception {
        IntegrationProfileFormat integrationProfileFormat1 = persistenceLayer.getIntegrationProfileFormatById(expectedIntegrationProfileFormatResult.getIntegrationProfileFormatId());
        assertEquals(expectedIntegrationProfileFormatResult.getIntegrationProfileId(), integrationProfileFormat1.getIntegrationProfileId());
        assertEquals(expectedIntegrationProfileFormatResult.isActive(), integrationProfileFormat1.isActive());
        assertNotNull(integrationProfileFormat1.getIntegrationProfileId());
    }

    @Test
    public void updateIntegrationProfileFormat() throws Exception {
        expectedUpdateIntegrationProfileFormatResult = persistenceLayer.addIntegrationProfileFormat(expectedUpdateIntegrationProfileFormatResult);
        expectedUpdateIntegrationProfileFormatResult.setTransformer("API Update");

        IntegrationProfileFormat integrationProfile1 = persistenceLayer.updateIntegrationProfileFormat(expectedUpdateIntegrationProfileFormatResult);

        assertEquals(expectedUpdateIntegrationProfileFormatResult.getIntegrationProfileId(), integrationProfile1.getIntegrationProfileId());
        assertEquals(expectedUpdateIntegrationProfileFormatResult.isActive(), integrationProfile1.isActive());
        assertEquals(expectedUpdateIntegrationProfileFormatResult.getTransformer(), integrationProfile1.getTransformer());
        assertNotNull(integrationProfile1.getIntegrationProfileFormatId());
        assertTrue(integrationProfile1.getIntegrationProfileFormatAttributes().size() == 2);
    }

    @Test
    public void getAllIntegrationProfileFormats() throws Exception {
        List<IntegrationProfileFormat> integrationProfileList = persistenceLayer.getAllIntegrationProfileFormats();
        assertEquals(integrationProfileList.size(), 2);
    }

    @Test
    public void deleteIntegrationProfileFormat() throws Exception {
        persistenceLayer.deleteIntegrationProfileFormat(21);
        assertNull(persistenceLayer.getIntegrationProfileFormatById(21));
    }

    private static class MyModule extends AbstractModule {
        protected void configure() {
            MapBinder<Class, IMyBatisJDBCTransact> myBatisQueryBuilderMap = MapBinder.newMapBinder(binder(), Class.class, IMyBatisJDBCTransact.class);
            myBatisQueryBuilderMap.addBinding(IntegrationProfileFormat.class).to(IntegrationProfileFormatJDBCTransact.class);
        }
    }

}
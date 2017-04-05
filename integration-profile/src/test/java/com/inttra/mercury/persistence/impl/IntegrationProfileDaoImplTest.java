package com.inttra.mercury.persistence.impl;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisJDBCTransact;
import com.inttra.mercury.connectors.db.aurora.client.IAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.client.LocalAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.transact.Transact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactJavaImpl;
import com.inttra.mercury.model.aurora.builder.integrationprofile.IntegrationProfileJDBCTransact;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.resources.IIntegrationProfileResource;
import com.inttra.mercury.resources.impl.IntegrationProfileResource;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


public class IntegrationProfileDaoImplTest {

    @Mock
    private static ITransact<IntegrationProfile> transact = (Transact<IntegrationProfile>) mock(Transact.class);
    private static IIntegrationProfileDao persistenceLayer;

    private static IntegrationProfile expectedIntegrationProfileResult = null;
    private static IntegrationProfile expectedUpdateIntegrationProfileResult = null;
    private static List<IntegrationProfile> expectedIntegrationProfileList = null;

    @BeforeClass
    public static void before() {
        final Injector injector = Guice.createInjector(new IntegrationProfileDaoImplTest.MyModule());
        persistenceLayer = new IntegrationProfileDaoImpl(transact);

        expectedIntegrationProfileResult = new IntegrationProfile();
        expectedIntegrationProfileResult.setIntegrationProfileId(16);
        expectedIntegrationProfileResult.setNetworkParticipantId("0d1fef1f-fd9e-4cbb-a7e6-e7afe9efdf62");
        expectedIntegrationProfileResult.setName("APISimple Test Update");
        expectedIntegrationProfileResult.setIntegrationProtocolCode("APISimple");
        expectedIntegrationProfileResult.setStatus("Active");
        expectedIntegrationProfileResult.setCreatedDateUtc(new Date());
        expectedIntegrationProfileResult.setCreatedBy("100");
        expectedIntegrationProfileResult.setLastModifiedByDateUtc(new Date());
        expectedIntegrationProfileResult.setLastModifiedBy("100");

        IntegrationProfileAttribute integrationProfileAttribute1 = new IntegrationProfileAttribute();
        integrationProfileAttribute1.setIntegrationProfileAttributeId(9);
        integrationProfileAttribute1.setCode("FTP_ID");
        integrationProfileAttribute1.setValue("TestInsert");
        integrationProfileAttribute1.setCreatedDateUtc(new Date());
        integrationProfileAttribute1.setCreatedBy("100");
        integrationProfileAttribute1.setLastModifiedByDateUtc(new Date());
        integrationProfileAttribute1.setLastModifiedBy("100");

        List<IntegrationProfileAttribute> integrationProfileAttributes = new ArrayList<>();
        integrationProfileAttributes.add(integrationProfileAttribute1);

        expectedIntegrationProfileResult.setIntegrationProfileAttributes(integrationProfileAttributes);

        expectedUpdateIntegrationProfileResult = new IntegrationProfile();
        expectedUpdateIntegrationProfileResult.setIntegrationProfileId(17);
        expectedUpdateIntegrationProfileResult.setNetworkParticipantId("0d1fef1f-fd9e-4cbb-a7e6-e7afe9efdf62");
        expectedUpdateIntegrationProfileResult.setName("APISimple Test Update");
        expectedUpdateIntegrationProfileResult.setIntegrationProtocolCode("APISimple");
        expectedUpdateIntegrationProfileResult.setStatus("Active");
        expectedUpdateIntegrationProfileResult.setCreatedDateUtc(new Date());
        expectedUpdateIntegrationProfileResult.setCreatedBy("100");
        expectedUpdateIntegrationProfileResult.setLastModifiedByDateUtc(new Date());
        expectedUpdateIntegrationProfileResult.setLastModifiedBy("100");

        IntegrationProfileAttribute integrationProfileAttribute2 = new IntegrationProfileAttribute();
        integrationProfileAttribute2.setIntegrationProfileAttributeId(9);
        integrationProfileAttribute2.setCode("FTP_ID");
        integrationProfileAttribute2.setValue("TestInsert");
        integrationProfileAttribute2.setCreatedDateUtc(new Date());
        integrationProfileAttribute2.setCreatedBy("100");
        integrationProfileAttribute2.setLastModifiedByDateUtc(new Date());
        integrationProfileAttribute2.setLastModifiedBy("100");

        IntegrationProfileAttribute integrationProfileAttribute3 = new IntegrationProfileAttribute();
        integrationProfileAttribute3.setIntegrationProfileAttributeId(10);
        integrationProfileAttribute3.setCode("FTP_ID");
        integrationProfileAttribute3.setValue("TestInsert");
        integrationProfileAttribute3.setCreatedDateUtc(new Date());
        integrationProfileAttribute3.setCreatedBy("100");
        integrationProfileAttribute3.setLastModifiedByDateUtc(new Date());
        integrationProfileAttribute3.setLastModifiedBy("100");

        List<IntegrationProfileAttribute> integrationProfileAttributes1 = new ArrayList<>();
        integrationProfileAttributes1.add(integrationProfileAttribute2);
        integrationProfileAttributes1.add(integrationProfileAttribute3);

        expectedUpdateIntegrationProfileResult.setIntegrationProfileAttributes(integrationProfileAttributes1);

        expectedIntegrationProfileList = new ArrayList<>();
        expectedIntegrationProfileList.add(expectedIntegrationProfileResult);
        expectedIntegrationProfileList.add(expectedUpdateIntegrationProfileResult);
    }

    @Test
    public void getIntegrationProfileById() throws Exception {
        IntegrationProfile integrationProfile = new IntegrationProfile();
        integrationProfile.setIntegrationProfileId(16);

        when(transact.select(integrationProfile)).thenReturn(expectedIntegrationProfileResult);

        IntegrationProfile integrationProfile1 = persistenceLayer.getIntegrationProfileById(16);
        assertEquals(expectedIntegrationProfileResult.getNetworkParticipantId(), integrationProfile1.getNetworkParticipantId());
        assertEquals(expectedIntegrationProfileResult.getStatus(), integrationProfile1.getStatus());
        assertNotNull(integrationProfile1.getIntegrationProfileId());
    }

    @Test
    public void getIntegrationProfile() throws Exception {
        //TODO: Implement this test
    }

    @Test
    public void getAllIntegrationProfiles() throws Exception {
        when(transact.select(new IntegrationProfile(), null, null, null)).thenReturn(expectedIntegrationProfileList);
        List<IntegrationProfile> integrationProfileList = persistenceLayer.getAllIntegrationProfiles();
        assertEquals(expectedIntegrationProfileList.size(), integrationProfileList.size());
    }

    @Test
    public void addIntegrationProfile() throws Exception {
        when(transact.select(expectedIntegrationProfileResult)).thenReturn(expectedIntegrationProfileResult);

        IntegrationProfile integrationProfile1 = persistenceLayer.addIntegrationProfile(expectedIntegrationProfileResult);

        assertEquals(expectedIntegrationProfileResult.getNetworkParticipantId(), integrationProfile1.getNetworkParticipantId());
        assertEquals(expectedIntegrationProfileResult.getStatus(), integrationProfile1.getStatus());
        assertNotNull(integrationProfile1.getIntegrationProfileId());

    }

    @Test
    public void updateIntegrationProfile() throws Exception {
        when(transact.select(expectedUpdateIntegrationProfileResult)).thenReturn(expectedUpdateIntegrationProfileResult);

        IntegrationProfile integrationProfile1 = persistenceLayer.updateIntegrationProfile(expectedUpdateIntegrationProfileResult);

        assertEquals(expectedUpdateIntegrationProfileResult.getNetworkParticipantId(), integrationProfile1.getNetworkParticipantId());
        assertEquals(expectedUpdateIntegrationProfileResult.getStatus(), integrationProfile1.getStatus());
        assertEquals(expectedUpdateIntegrationProfileResult.getIntegrationProtocolCode(), integrationProfile1.getIntegrationProtocolCode());
        assertEquals(expectedUpdateIntegrationProfileResult.getName(), integrationProfile1.getName());
        assertNotNull(integrationProfile1.getIntegrationProfileId());
        assertTrue(integrationProfile1.getIntegrationProfileAttributes().size() == 2);
    }

    @Test
    public void deleteIntegrationProfile() throws Exception {
        persistenceLayer.deleteIntegrationProfile(21);
    }

    private static class MyModule extends AbstractModule {

        protected void configure() {
            bind(IAuroraDBClient.class).to(LocalAuroraDBClient.class);

            bind(new TypeLiteral<ITransact<IntegrationProfile>>() {
            }).annotatedWith(TransactJavaImpl.class)
                  .to(new TypeLiteral<Transact<IntegrationProfile>>() {
                  });

            bind(IIntegrationProfileDao.class).to(IntegrationProfileDaoImpl.class);
            bind(IIntegrationProfileResource.class).to(IntegrationProfileResource.class);

            MapBinder<Class, IMyBatisJDBCTransact> myBatisQueryBuilderMap = MapBinder.newMapBinder(binder(), Class.class, IMyBatisJDBCTransact.class);
            myBatisQueryBuilderMap.addBinding(IntegrationProfile.class).to(IntegrationProfileJDBCTransact.class);
        }
    }
}

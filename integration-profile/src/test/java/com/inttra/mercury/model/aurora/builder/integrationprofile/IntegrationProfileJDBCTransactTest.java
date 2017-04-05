package com.inttra.mercury.model.aurora.builder.integrationprofile;

import com.google.inject.*;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisJDBCTransact;
import com.inttra.mercury.connectors.db.aurora.client.IAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.client.LocalAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.transact.Transact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactJavaImpl;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.persistence.impl.IntegrationProfileDaoImpl;
import com.inttra.mercury.resources.IIntegrationProfileResource;
import com.inttra.mercury.resources.impl.IntegrationProfileResource;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Created by rnd001 on 3/24/2017.
 */
@Category(IntegrationTest.class)
public class IntegrationProfileJDBCTransactTest {
/*
    private static IntegrationProfileJDBCTransact transact = null;

    private static IntegrationProfile expectedIntegrationProfileResult = null;
    private static IntegrationProfile expectedUpdateIntegrationProfileResult = null;
    private static List<IntegrationProfile> expectedIntegrationProfileList = null;

    @BeforeClass
    public static void setUp() throws Exception {
        final Injector injector = Guice.createInjector(new IntegrationProfileJDBCTransactTest.MyModule());
        transact = new IntegrationProfileJDBCTransact(new LocalAuroraDBClient());

        expectedIntegrationProfileResult = new IntegrationProfile();
//        expectedIntegrationProfileResult.setIntegrationProfileId(16);
        expectedIntegrationProfileResult.setNetworkParticipantId("0d1fef1f-fd9e-4cbb-a7e6-e7afe9efdf63");
        expectedIntegrationProfileResult.setName("APISimple Test");
        expectedIntegrationProfileResult.setIntegrationProtocolCode("APISimple");
        expectedIntegrationProfileResult.setStatus("Active");
        expectedIntegrationProfileResult.setCreatedDateUtc(new Date());
        expectedIntegrationProfileResult.setCreatedBy("100");
        expectedIntegrationProfileResult.setLastModifiedByDateUtc(new Date());
        expectedIntegrationProfileResult.setLastModifiedBy("100");

        IntegrationProfileAttribute integrationProfileAttribute1 = new IntegrationProfileAttribute();
//        integrationProfileAttribute1.setIntegrationProfileAttributeId(9);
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
//        expectedUpdateIntegrationProfileResult.setIntegrationProfileId(17);
        expectedUpdateIntegrationProfileResult.setNetworkParticipantId("0d1fef1f-fd9e-4cbb-a7e6-e7afe9efdf63");
        expectedUpdateIntegrationProfileResult.setName("APISimple Test Update");
        expectedUpdateIntegrationProfileResult.setIntegrationProtocolCode("APISimple");
        expectedUpdateIntegrationProfileResult.setStatus("Active");
        expectedUpdateIntegrationProfileResult.setCreatedDateUtc(new Date());
        expectedUpdateIntegrationProfileResult.setCreatedBy("100");
        expectedUpdateIntegrationProfileResult.setLastModifiedByDateUtc(new Date());
        expectedUpdateIntegrationProfileResult.setLastModifiedBy("100");

        IntegrationProfileAttribute integrationProfileAttribute2 = new IntegrationProfileAttribute();
        integrationProfileAttribute2.setCode("FTP_ID");
        integrationProfileAttribute2.setValue("TestUpdate");

        IntegrationProfileAttribute integrationProfileAttribute3 = new IntegrationProfileAttribute();
        integrationProfileAttribute3.setCode("FTP_ID");
        integrationProfileAttribute3.setValue("TestInsert");


        List<IntegrationProfileAttribute> integrationProfileAttributes1 = new ArrayList<>();
        integrationProfileAttributes1.add(integrationProfileAttribute2);
        integrationProfileAttributes1.add(integrationProfileAttribute3);

        expectedUpdateIntegrationProfileResult.setIntegrationProfileAttributes(integrationProfileAttributes1);

        expectedIntegrationProfileList = new ArrayList<>();
        expectedIntegrationProfileList.add(expectedIntegrationProfileResult);
        expectedIntegrationProfileList.add(expectedUpdateIntegrationProfileResult);
    }

    @AfterClass
    public static void tearDown() throws Exception {

    }

    @Test
    public void selectById() throws Exception {

        transact.insert(expectedIntegrationProfileResult);

        IntegrationProfile integrationProfile = new IntegrationProfile();
        integrationProfile.setIntegrationProfileId(expectedIntegrationProfileResult.getIntegrationProfileId());
        IntegrationProfile integrationProfile1 = transact.selectById(integrationProfile);
        assertEquals(expectedIntegrationProfileResult.getNetworkParticipantId(), integrationProfile1.getNetworkParticipantId());
        assertEquals(expectedIntegrationProfileResult.getStatus(), integrationProfile1.getStatus());
        assertNotNull(integrationProfile1.getIntegrationProfileId());
    }

    @Test
    public void select() throws Exception {
        transact.insert(expectedIntegrationProfileResult);
        transact.insert(expectedUpdateIntegrationProfileResult);

        IntegrationProfile integrationProfile = new IntegrationProfile();

        IntegrationProfileAttribute integrationProfileAttribute2 = new IntegrationProfileAttribute();
//        integrationProfileAttribute2.setIntegrationProfileAttributeId(9);
        integrationProfileAttribute2.setCode("FTP_ID");
        integrationProfileAttribute2.setValue("TestUpdate");

        IntegrationProfileAttribute integrationProfileAttribute3 = new IntegrationProfileAttribute();
//        integrationProfileAttribute3.setIntegrationProfileAttributeId(10);
        integrationProfileAttribute3.setCode("FTP_ID");
        integrationProfileAttribute3.setValue("TestInsert");

        List<IntegrationProfileAttribute> integrationProfileAttributes1 = new ArrayList<>();
        integrationProfileAttributes1.add(integrationProfileAttribute2);
        integrationProfileAttributes1.add(integrationProfileAttribute3);

        integrationProfile.setIntegrationProfileAttributes(integrationProfileAttributes1);

        List<IntegrationProfile> integrationProfiles = transact.select(integrationProfile);
        assertEquals(expectedUpdateIntegrationProfileResult.getIntegrationProfileId(), integrationProfiles.get(0).getIntegrationProfileId());
        assertEquals(expectedUpdateIntegrationProfileResult.getStatus(), integrationProfiles.get(0).getStatus());
        assertNotNull(integrationProfiles.get(0).getIntegrationProfileId());
    }

    @Test
    public void insert() throws Exception {
        transact.insert(expectedIntegrationProfileResult);

        IntegrationProfile integrationProfile1 = transact.selectById(expectedIntegrationProfileResult);

        assertEquals(expectedIntegrationProfileResult.getNetworkParticipantId(), integrationProfile1.getNetworkParticipantId());
        assertEquals(expectedIntegrationProfileResult.getStatus(), integrationProfile1.getStatus());
        assertNotNull(integrationProfile1.getIntegrationProfileId());

    }

    @Test
    public void update() throws Exception {

        transact.insert(expectedIntegrationProfileResult);

        expectedUpdateIntegrationProfileResult.setIntegrationProfileId(expectedIntegrationProfileResult.getIntegrationProfileId());
        expectedUpdateIntegrationProfileResult.getIntegrationProfileAttributes().get(0)
              .setIntegrationProfileAttributeId((expectedIntegrationProfileResult.getIntegrationProfileAttributes().get(0).getIntegrationProfileAttributeId()));

        expectedUpdateIntegrationProfileResult.getIntegrationProfileAttributes().get(0)
              .setIntegrationProfileId((expectedIntegrationProfileResult.getIntegrationProfileId()));
        expectedUpdateIntegrationProfileResult.getIntegrationProfileAttributes().get(1)
              .setIntegrationProfileId((expectedIntegrationProfileResult.getIntegrationProfileId()));

        transact.upsert(expectedUpdateIntegrationProfileResult);

        IntegrationProfile integrationProfile1 = transact.selectById(expectedUpdateIntegrationProfileResult);

        assertEquals(expectedUpdateIntegrationProfileResult.getNetworkParticipantId(), integrationProfile1.getNetworkParticipantId());
        assertEquals(expectedUpdateIntegrationProfileResult.getStatus(), integrationProfile1.getStatus());
        assertEquals(expectedUpdateIntegrationProfileResult.getIntegrationProtocolCode(), integrationProfile1.getIntegrationProtocolCode());
        assertEquals(expectedUpdateIntegrationProfileResult.getName(), integrationProfile1.getName());
        assertNotNull(integrationProfile1.getIntegrationProfileId());
        assertTrue(integrationProfile1.getIntegrationProfileAttributes().size() == 2);

    }

    @Test
    public void delete() throws Exception {

        IntegrationProfile integrationProfile = new IntegrationProfile();
        integrationProfile.setIntegrationProfileId(20);
        transact.delete(integrationProfile);
    }

    private static class MyModule extends AbstractModule {

        protected void configure() {
            bind(new TypeLiteral<ITransact<IntegrationProfile>>() {
            }).annotatedWith(TransactJavaImpl.class)
                  .to(new TypeLiteral<Transact<IntegrationProfile>>() {
                  });

            bind(IAuroraDBClient.class).to(LocalAuroraDBClient.class);

            bind(IIntegrationProfileDao.class).to(IntegrationProfileDaoImpl.class);
            bind(IIntegrationProfileResource.class).to(IntegrationProfileResource.class);

            MapBinder<Class, IMyBatisJDBCTransact> jdbcTransactMap = MapBinder.newMapBinder(binder(), Class.class, IMyBatisJDBCTransact.class);
            jdbcTransactMap.addBinding(IntegrationProfile.class).to(IntegrationProfileJDBCTransact.class);
        }
    }
*/
}
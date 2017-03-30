package com.inttra.mercury.model.aurora.builder.integrationprofile;

import com.google.inject.*;
import com.google.inject.multibindings.MapBinder;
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

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Created by rnd001 on 3/24/2017.
 */
public class IntegrationProfileJDBCTransactTest {

    private static ITransact<IntegrationProfile> transact = null;

    @BeforeClass
    public static void setUp() throws Exception {
        final Injector injector = Guice.createInjector(new IntegrationProfileJDBCTransactTest.MyModule());
        transact = injector.getInstance(Key.get(new TypeLiteral<ITransact<IntegrationProfile>>() {
        }, TransactJavaImpl.class));
    }

    @AfterClass
    public static void tearDown() throws Exception {

    }

    @Test
    public void selectById() throws Exception {
        IntegrationProfile integrationProfile = new IntegrationProfile();
        integrationProfile.setIntegrationProfileId(1);
        transact.select(integrationProfile);
    }

    @Test
    public void select() throws Exception {

    }

    @Test
    public void insert() throws Exception {

        IntegrationProfile integrationProfile = new IntegrationProfile();
        integrationProfile.setIntegrationProfileId(4);
        integrationProfile.setNetworkParticipantId("0d1fef1f-fd9e-4cbb-a7e6-e7afe9efdf62");
        integrationProfile.setName("APISimple Test");
        integrationProfile.setIntegrationProtocolCode("APISimple");
        integrationProfile.setStatus("Active");
        integrationProfile.setCreatedDateUtc(new Date());
        integrationProfile.setCreatedBy("100");
        integrationProfile.setLastModifiedByDateUtc(new Date());
        integrationProfile.setLastModifiedBy("100");

        IntegrationProfileAttribute integrationProfileAttribute = new IntegrationProfileAttribute();
        integrationProfileAttribute.setCode("FTP_ID");
        integrationProfileAttribute.setValue("TestInsert");
        integrationProfileAttribute.setCreatedDateUtc(new Date());
        integrationProfileAttribute.setCreatedBy("100");
        integrationProfileAttribute.setLastModifiedByDateUtc(new Date());
        integrationProfileAttribute.setLastModifiedBy("100");

        List<IntegrationProfileAttribute> integrationProfileAttributes = new ArrayList<>();
        integrationProfileAttributes.add(integrationProfileAttribute);

        integrationProfile.setIntegrationProfileAttributes(integrationProfileAttributes);

        transact.insert(integrationProfile);

        IntegrationProfile integrationProfile1 = transact.select(integrationProfile);

        assertEquals(integrationProfile.getNetworkParticipantId(), integrationProfile1.getNetworkParticipantId());
        assertEquals(integrationProfile.getStatus(), integrationProfile1.getStatus());
        assertNotNull(integrationProfile1.getIntegrationProfileId());

    }

    @Test
    public void update() throws Exception {

    }

    @Test
    public void delete() throws Exception {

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

}
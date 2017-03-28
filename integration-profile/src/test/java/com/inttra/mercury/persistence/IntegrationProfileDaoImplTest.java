package com.inttra.mercury.persistence;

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
import com.inttra.mercury.persistence.impl.IntegrationProfileDaoImpl;
import com.inttra.mercury.resources.IIntegrationProfileResource;
import com.inttra.mercury.resources.impl.IntegrationProfileResource;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;


public class IntegrationProfileDaoImplTest {

    private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
    private static IIntegrationProfileDao persistenceLayer;



    @BeforeClass
    public static void before() {
        final Injector injector = Guice.createInjector(new IntegrationProfileDaoImplTest.MyModule());
        persistenceLayer = injector.getInstance(IIntegrationProfileDao.class);
    }

    @Test
    public void getIntegrationProfileById() throws Exception {
        IntegrationProfile integrationProfile = persistenceLayer.getIntegrationProfileById(3);
        System.out.println(integrationProfile.getName());
    }

    @Test
    public void addIntegrationProfile() throws Exception {
        IntegrationProfile integrationProfile = new IntegrationProfile();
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

        IntegrationProfile integrationProfile1 = persistenceLayer.addIntegrationProfile(integrationProfile);

        assertEquals(integrationProfile.getNetworkParticipantId(), integrationProfile1.getNetworkParticipantId());
        assertEquals(integrationProfile.getStatus(), integrationProfile1.getStatus());
        assertNotNull(integrationProfile1.getIntegrationProfileId());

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

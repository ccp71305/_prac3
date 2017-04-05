package com.inttra.mercury.persistence.impl;

import com.codahale.metrics.MetricRegistry;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.connectors.db.aurora.client.IAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.client.LocalAuroraDBClient;
import com.inttra.mercury.model.aurora.builder.integrationprofile.IntegrationProfileMapper;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.resources.IIntegrationProfileResource;
import com.inttra.mercury.resources.impl.IntegrationProfileResource;
import io.dropwizard.db.DataSourceFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mybatis.guice.MyBatisModule;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;


public class IntegrationProfileDaoImplTest {

    private static IIntegrationProfileDao persistenceLayer;

    private static IntegrationProfile expectedIntegrationProfileResult = null;
    private static IntegrationProfile expectedUpdateIntegrationProfileResult = null;
    private static List<IntegrationProfile> expectedIntegrationProfileList = null;

    @BeforeClass
    public static void before() {
        DataSourceFactory dataSourceFactory = new DataSourceFactory();
        dataSourceFactory.setDriverClass("com.mysql.jdbc.Driver");
        dataSourceFactory.setUrl("jdbc:mysql://localhost:3306/Network");
        dataSourceFactory.setUser("root");

        final DataSource dataSource = dataSourceFactory.build(new MetricRegistry(), "test");
        final Injector injector = Guice.createInjector(
                new IntegrationProfileDaoImplTest.MyModule(),
                new MyBatisModule() {
                    @Override
                    protected void initialize() {
                        environmentId("development");
                        install(JdbcHelper.MySQL);

                        bind(DataSource.class).toInstance(dataSource);
                        bindTransactionFactoryType(JdbcTransactionFactory.class);

                        addMapperClass(IntegrationProfileMapper.class);
                    }
                }
        );

        persistenceLayer = injector.getInstance(IntegrationProfileDaoImpl.class);

        expectedIntegrationProfileResult = new IntegrationProfile();
        expectedIntegrationProfileResult.setNetworkParticipantId("0d1fef1f-fd9e-4cbb-a7e6-e7afe9efdf63");

        expectedIntegrationProfileResult.setName("APISimple Test Update");
        expectedIntegrationProfileResult.setIntegrationProtocolCode("APISimple");
        expectedIntegrationProfileResult.setStatus("Active");
        expectedIntegrationProfileResult.setCreatedDateUtc(new Date());
        expectedIntegrationProfileResult.setCreatedBy("100");
        expectedIntegrationProfileResult.setLastModifiedByDateUtc(new Date());
        expectedIntegrationProfileResult.setLastModifiedBy("100");

        IntegrationProfileAttribute integrationProfileAttribute1 = new IntegrationProfileAttribute();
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
        integrationProfileAttribute2.setValue("TestInsert");
        integrationProfileAttribute2.setCreatedDateUtc(new Date());
        integrationProfileAttribute2.setCreatedBy("100");
        integrationProfileAttribute2.setLastModifiedByDateUtc(new Date());
        integrationProfileAttribute2.setLastModifiedBy("100");

        IntegrationProfileAttribute integrationProfileAttribute3 = new IntegrationProfileAttribute();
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
        expectedIntegrationProfileResult = persistenceLayer.addIntegrationProfile(expectedIntegrationProfileResult);
        expectedUpdateIntegrationProfileResult = persistenceLayer.addIntegrationProfile(expectedUpdateIntegrationProfileResult);

    }

    @AfterClass
    public static void after() {
        expectedIntegrationProfileList.forEach(profile -> persistenceLayer.deleteIntegrationProfile(profile.getIntegrationProfileId()));
    }

    @Test
    public void getIntegrationProfileById() throws Exception {
        persistenceLayer.addIntegrationProfile(expectedIntegrationProfileResult);
        IntegrationProfile integrationProfile1 = persistenceLayer.getIntegrationProfileById(expectedIntegrationProfileResult.getIntegrationProfileId());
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
        List<IntegrationProfile> integrationProfileList = persistenceLayer.getAllIntegrationProfiles();
        assertEquals(expectedIntegrationProfileList.size(), integrationProfileList.size());
    }

    @Test
    public void addIntegrationProfile() throws Exception {
        IntegrationProfile integrationProfile1 = persistenceLayer.addIntegrationProfile(expectedIntegrationProfileResult);

        assertEquals(expectedIntegrationProfileResult.getNetworkParticipantId(), integrationProfile1.getNetworkParticipantId());
        assertEquals(expectedIntegrationProfileResult.getStatus(), integrationProfile1.getStatus());
        assertNotNull(integrationProfile1.getIntegrationProfileId());
    }

    @Test
    public void updateIntegrationProfile() throws Exception {
        IntegrationProfile integrationProfile1 = persistenceLayer.updateIntegrationProfile(expectedUpdateIntegrationProfileResult);

        assertEquals(expectedUpdateIntegrationProfileResult.getNetworkParticipantId(), integrationProfile1.getNetworkParticipantId());
        assertEquals(expectedUpdateIntegrationProfileResult.getStatus(), integrationProfile1.getStatus());
        assertEquals(expectedUpdateIntegrationProfileResult.getIntegrationProtocolCode(), integrationProfile1.getIntegrationProtocolCode());
        assertEquals(expectedUpdateIntegrationProfileResult.getName(), integrationProfile1.getName());
        assertNotNull(integrationProfile1.getIntegrationProfileId());
        assertEquals(integrationProfile1.getIntegrationProfileAttributes().size(), 2);
    }

    @Test
    public void deleteIntegrationProfile() throws Exception {
        expectedIntegrationProfileList.forEach(
                x -> persistenceLayer.deleteIntegrationProfile(x.getIntegrationProfileId()));

        expectedIntegrationProfileList.forEach(
                x -> {
                    IntegrationProfile profile = persistenceLayer.getIntegrationProfileById(x.getIntegrationProfileId());
                    assertNull(profile);
                });
    }

    private static class MyModule extends AbstractModule {

        protected void configure() {
            bind(IAuroraDBClient.class).to(LocalAuroraDBClient.class);

/*            bind(new TypeLiteral<ITransact<IntegrationProfile>>() {
            }).annotatedWith(TransactJavaImpl.class)
                  .to(new TypeLiteral<Transact<IntegrationProfile>>() {
                  });*/

            bind(IIntegrationProfileDao.class).to(IntegrationProfileDaoImpl.class);
            bind(IIntegrationProfileResource.class).to(IntegrationProfileResource.class);

        }
    }
}

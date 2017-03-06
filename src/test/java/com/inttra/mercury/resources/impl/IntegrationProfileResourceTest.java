package com.inttra.mercury.resources.impl;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.transact.TransactWithDocument;
import com.inttra.mercury.model.dynamodb.builder.integrationprofile.IntegrationProfileItemBuilder;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.persistence.impl.IntegrationProfileDaoImpl;
import com.inttra.mercury.resources.IIntegrationProfileResource;
import org.junit.Before;

/**
 * Test for Network Participant Resource
 * Created by rnd001 on 2/23/2017.
 */
public class IntegrationProfileResourceTest {

    private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";

    private IIntegrationProfileResource instance;

    @Before
    public void setUp() throws Exception {
        Injector injector = Guice.createInjector(new MyModule());
        instance = injector.getInstance(IIntegrationProfileResource.class);
    }

    /**
     * Guice Setup
     */
    private static class MyModule extends AbstractModule {
        protected void configure() {
            bind(IIntegrationProfileResource.class).to(IntegrationProfileResource.class);
            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

            bind(IIntegrationProfileDao.class).to(IntegrationProfileDaoImpl.class);
            bind(new TypeLiteral<ITransact<IntegrationProfile>>() {}).to(new TypeLiteral<TransactWithDocument<IntegrationProfile>>() {});
            MapBinder<Class, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), Class.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(IntegrationProfile.class).to(IntegrationProfileItemBuilder.class);
        }
    }

    /**
     * Fake DAO for unit testing
     */
    private static class FakeDao implements IIntegrationProfileDao {
        public IntegrationProfile getIntegrationProfileById(String id) {
            IntegrationProfile participant = new IntegrationProfile();
            return participant;
        }
    }
}
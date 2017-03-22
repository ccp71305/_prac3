package com.inttra.mercury.connectors.db.dynamodb.transact;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.model.dynamodb.builder.integrationprofile.IntegrationProfileItemBuilder;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.runners.MethodSorters;


@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TransactWithMapperTest extends AbstractTransactTest {

    @BeforeClass
    public static void setUp() throws Exception {
        final Injector injector = Guice.createInjector(new TransactWithMapperTest.MyModule());
        transact = injector.getInstance(ITransact.class);
    }

    /**
     * Guice Configuration
     */
    public static class MyModule extends AbstractModule {
        protected void configure() {
            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);
            bind(com.inttra.mercury.connectors.db.ITransact.class).to(TransactWithMapper.class);
            MapBinder<Class, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), Class.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(IntegrationProfile.class).to(IntegrationProfileItemBuilder.class);

        }
    }

}
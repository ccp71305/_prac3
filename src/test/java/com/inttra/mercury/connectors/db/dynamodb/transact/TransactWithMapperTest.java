package com.inttra.mercury.connectors.db.dynamodb.transact;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.dynamodb.Transact.TransactWithMapper;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.dynamodb.builder.country.CountryItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.location.LocationItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.subdivision.Subdivision;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.runners.MethodSorters;

/**
 * Created by rnd001 on 2/10/2017.
 */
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
            MapBinder<String, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), String.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(NetworkParticipant.class.getName()).to(NetworkParticipantItemBuilder.class);
            myBinder.addBinding(Country.class.getName()).to(CountryItemBuilder.class);
            myBinder.addBinding(Subdivision.class.getName()).to(SubdivisionItemBuilder.class);
            myBinder.addBinding(Location.class.getName()).to(LocationItemBuilder.class);

        }
    }

}
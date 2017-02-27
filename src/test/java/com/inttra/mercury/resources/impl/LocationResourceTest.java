package com.inttra.mercury.resources.impl;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.dynamodb.transact.TransactWithDocument;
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
import com.inttra.mercury.persistence.ILocationDao;
import com.inttra.mercury.persistence.impl.LocationDaoImpl;
import com.inttra.mercury.resources.ILocationResource;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Test Class for Location Resource
 * Created by rnd001 on 2/23/2017.
 */
public class LocationResourceTest {

    private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";

    private ILocationResource instance;

    @Before
    public void setUp() throws Exception {
        Injector injector = Guice.createInjector(new MyModule());
        instance = injector.getInstance(ILocationResource.class);
    }

    @Test
    public void addNewLocation() throws Exception {
        instance.addNewLocation(new Location().setId(SAMPLE_UUID_STRING)
                .setStandardName("Location"));

        Location location = (Location) instance.getLocationById(SAMPLE_UUID_STRING);
        assertEquals(location.getStandardName(), "Location");
    }

    @Test
    public void getLocationById() throws Exception {
        instance.addNewLocation(new Location().setId(SAMPLE_UUID_STRING)
                .setStandardName("Location"));

        Location location = (Location) instance.getLocationById(SAMPLE_UUID_STRING);
        assertEquals(location.getStandardName(), "Location");
    }

    @Test
    public void getLocation() throws Exception {
        instance.addNewLocation(new Location().setId(SAMPLE_UUID_STRING)
                .setStandardName("Location"));
        
        Location location = (Location) instance.getLocation("Location", 10, "Ascending", "Location");
        assertEquals(location.getStandardName(), "Location");
    }

    /**
     * Guice Setup
     */
    private static class MyModule extends AbstractModule {
        protected void configure() {
            bind(ILocationResource.class).to(LocationResource.class);
            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

            bind(ILocationDao.class).to(LocationDaoImpl.class);
            bind(new TypeLiteral<ITransact<Location>>() {}).to(new TypeLiteral<TransactWithDocument<Location>>() {});
            MapBinder<String, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), String.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(NetworkParticipant.class.getName()).to(NetworkParticipantItemBuilder.class);
            myBinder.addBinding(Country.class.getName()).to(CountryItemBuilder.class);
            myBinder.addBinding(Subdivision.class.getName()).to(SubdivisionItemBuilder.class);
            myBinder.addBinding(Location.class.getName()).to(LocationItemBuilder.class);

        }
    }

}
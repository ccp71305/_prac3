package com.inttra.mercury.persistence;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.dynamodb.transact.TransactWithDocument;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.mongo.FakeMongoTransact;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.dynamodb.builder.country.CountryItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.location.LocationItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.persistence.impl.LocationDaoImpl;
import com.inttra.mercury.resources.ILocationResource;
import com.inttra.mercury.resources.impl.LocationResource;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.text.ParseException;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;


/**
 * LocationDaoImplTest - Test for Location resource persistence via ILocationDao
 */
public class LocationDaoImplTest {

    private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
    private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);
    private ILocationDao persistenceLayer;

    @Before
    public void beforeEach() {
        final Injector injector = Guice.createInjector(new LocationDaoImplTest.MyModule());
        persistenceLayer = injector.getInstance(ILocationDao.class);
    }


    /**
     * Unit test for adding new Location
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void addNewLocation() throws IOException, ParseException {
        persistenceLayer.addNewLocation(new Location().setId(SAMPLE_UUID_STRING)
                .setStandardName("Location"));

        Location location = (Location) persistenceLayer.getLocationById(SAMPLE_UUID_STRING);
        assertEquals(location.getStandardName(), "Location");
    }

    /**
     * Unit test for get Location by Id
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getLocationById() throws IOException, ParseException {
        persistenceLayer.addNewLocation(new Location().setId(SAMPLE_UUID_STRING)
                .setStandardName("Location"));

        Location location = (Location) persistenceLayer.getLocationById(SAMPLE_UUID_STRING);
        assertEquals(location.getStandardName(), "Location");
    }

    /**
     * Unit test for getting location by Standard Name
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getLocation() throws IOException, ParseException {
        persistenceLayer.addNewLocation(new Location().setId(SAMPLE_UUID_STRING)
                .setStandardName("Location"));

        List<Location> location = persistenceLayer.getLocation("Location", 10, "Ascending", "Country");
        assertEquals(location.get(0).getStandardName(), "Location");
    }

    /**
     * Guice Configuration
     */
    private static class MyModule extends AbstractModule {

        protected void configure() {

            bind(ITransact.class).to(FakeMongoTransact.class);

            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

            bind(ILocationDao.class).to(LocationDaoImpl.class);
            bind(ILocationResource.class).to(LocationResource.class);

            bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Location>>() {
            }).to(new TypeLiteral<TransactWithDocument<Location>>() {
            });
            MapBinder<String, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), String.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(NetworkParticipant.class.getName()).to(NetworkParticipantItemBuilder.class);
            myBinder.addBinding(Country.class.getName()).to(CountryItemBuilder.class);
            myBinder.addBinding(Subdivision.class.getName()).to(SubdivisionItemBuilder.class);
            myBinder.addBinding(Location.class.getName()).to(LocationItemBuilder.class);

        }
    }
}

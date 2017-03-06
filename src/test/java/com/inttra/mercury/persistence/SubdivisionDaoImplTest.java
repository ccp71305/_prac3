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
import com.inttra.mercury.persistence.impl.SubdivisionDaoImpl;
import com.inttra.mercury.resources.ISubdivisionResource;
import com.inttra.mercury.resources.impl.SubdivisionResource;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.text.ParseException;
import java.util.UUID;

import static org.junit.Assert.assertEquals;


/**
 * SubdivisionDaoImplTest - Test for Country Resource Persistence via ISubdivisionDao
 */
public class SubdivisionDaoImplTest {

    private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
    private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);
    private ISubdivisionDao persistenceLayer;

    @Before
    public void beforeEach() {
        final Injector injector = Guice.createInjector(new SubdivisionDaoImplTest.MyModule());
        persistenceLayer = injector.getInstance(ISubdivisionDao.class);
    }

    /**
     * Unit test for adding Sub Division
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void addNewSubdivision() throws IOException, ParseException {
        persistenceLayer.addNewSubdivision(new Subdivision().setId(SAMPLE_UUID_STRING)
                .setStandardName("Subdivision"));

        Subdivision subdivision = (Subdivision) persistenceLayer.getSubdivisionById(SAMPLE_UUID_STRING);
        assertEquals(subdivision.getStandardName(), "Subdivision");
    }

    /**
     * Unit test for getting Subdivision resource by id
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getSubdivisionById() throws IOException, ParseException {
        persistenceLayer.addNewSubdivision(new Subdivision().setId(SAMPLE_UUID_STRING)
                .setStandardName("Subdivision"));

        Subdivision subdivision = (Subdivision) persistenceLayer.getSubdivisionById(SAMPLE_UUID_STRING);
        assertEquals(subdivision.getStandardName(), "Subdivision");
    }

    /**
     * Unit test for getting Subdivision resource by Standard Name
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getSubdivision() throws IOException, ParseException {
        persistenceLayer.addNewSubdivision(new Subdivision().setId(SAMPLE_UUID_STRING)
                .setStandardName("Subdivision"));

        Subdivision subdivision = (Subdivision) persistenceLayer.getSubdivision("Subdivision");
        assertEquals(subdivision.getStandardName(), "Subdivision");
    }

    /**
     * Guice Configuration
     */
    private static class MyModule extends AbstractModule {

        protected void configure() {
            bind(ITransact.class).to(FakeMongoTransact.class);

            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

            bind(ISubdivisionDao.class).to(SubdivisionDaoImpl.class);
            bind(ISubdivisionResource.class).to(SubdivisionResource.class);

            bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Subdivision>>() {
            }).to(new TypeLiteral<TransactWithDocument<Subdivision>>() {
            });
            MapBinder<Class, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), Class.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(NetworkParticipant.class).to(NetworkParticipantItemBuilder.class);
            myBinder.addBinding(Country.class).to(CountryItemBuilder.class);
            myBinder.addBinding(Subdivision.class).to(SubdivisionItemBuilder.class);
            myBinder.addBinding(Location.class).to(LocationItemBuilder.class);
        }
    }
}

package com.inttra.mercury.persistence;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.connectors.db.aurora.transact.TransactWithSQL;
import com.inttra.mercury.connectors.db.dynamodb.transact.TransactWithDocument;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.mongo.FakeMongoTransact;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.aurora.builder.country.CountryMyBatisQueryBuilder;
import com.inttra.mercury.model.aurora.builder.location.LocationMyBatisQueryBuilder;
import com.inttra.mercury.model.aurora.builder.networkparticipant.NetworkParticipantMyBatisQueryBuilder;
import com.inttra.mercury.model.aurora.builder.subdivision.SubdivisionMyBatisQueryBuilder;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.dynamodb.builder.country.CountryItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.location.LocationItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.location.LocationFunction;
import com.inttra.mercury.model.location.LocationIdentifierType;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.model.subdivision.SubdivisionIdentifierType;
import com.inttra.mercury.persistence.impl.LocationDaoImpl;
import com.inttra.mercury.persistence.impl.SubdivisionDaoImpl;
import com.inttra.mercury.resources.ILocationResource;
import com.inttra.mercury.resources.impl.LocationResource;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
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
        String id = UUID.randomUUID().toString();
        String identifier_id = UUID.randomUUID().toString();
        String aka_id = UUID.randomUUID().toString();
        String function_id = UUID.randomUUID().toString();

        Identifier<LocationIdentifierType> locationIdentifierTypeIdentifier = new Identifier<LocationIdentifierType>();
        locationIdentifierTypeIdentifier.setId(identifier_id).setValue("lizport").setType(LocationIdentifierType.loc_Type);

        List<Identifier<LocationIdentifierType>> identifierList = new ArrayList<Identifier<LocationIdentifierType>>();
        identifierList.add(locationIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setId(aka_id).setValue("Elizabeth").setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        LocationFunction function = new LocationFunction();
        function.setId(aka_id);
        function.setFunctionCode("port");

        List<LocationFunction> functionList = new ArrayList<LocationFunction>();
        functionList.add(function);

        persistenceLayer.addNewLocation(new Location().setId(id)
              .setStandardName("Elizabeth Port")
              .setStatus("active")
              .setIdentifiers(identifierList)
              .setAka(akaList).setFunctions(functionList)
        );

        Location location = (Location) persistenceLayer.getLocationById(id);
        assertEquals(location.getStandardName(), "Elizabeth Port");
        assertEquals(location.getIdentifiers().size(), 1);
        assertEquals(location.getAka().size(), 1);
        assertEquals(location.getFunctions().size(), 1);
        assertEquals(location.getIdentifiers().get(0).getValue(), "lizport");
        assertEquals(location.getAka().get(0).getValue(), "Elizabeth");
        assertEquals(location.getFunctions().get(0).getFunctionCode(), "port");
    }

    /**
     * Unit test for get Location by Id
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getLocationById() throws IOException, ParseException {
        String id = UUID.randomUUID().toString();
        String identifier_id = UUID.randomUUID().toString();
        String aka_id = UUID.randomUUID().toString();
        String function_id = UUID.randomUUID().toString();

        Identifier<LocationIdentifierType> locationIdentifierTypeIdentifier = new Identifier<LocationIdentifierType>();
        locationIdentifierTypeIdentifier.setId(identifier_id).setValue("lizport").setType(LocationIdentifierType.loc_Type);

        List<Identifier<LocationIdentifierType>> identifierList = new ArrayList<Identifier<LocationIdentifierType>>();
        identifierList.add(locationIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setId(aka_id).setValue("Elizabeth").setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        LocationFunction function = new LocationFunction();
        function.setId(aka_id);
        function.setFunctionCode("port");

        List<LocationFunction> functionList = new ArrayList<LocationFunction>();
        functionList.add(function);

        persistenceLayer.addNewLocation(new Location().setId(id)
              .setStandardName("Elizabeth Port")
              .setStatus("active")
              .setIdentifiers(identifierList)
              .setAka(akaList).setFunctions(functionList)
        );

        Location location = (Location) persistenceLayer.getLocationById(id);
        assertEquals(location.getStandardName(), "Elizabeth Port");
        assertEquals(location.getIdentifiers().size(), 1);
        assertEquals(location.getAka().size(), 1);
        assertEquals(location.getFunctions().size(), 1);
        assertEquals(location.getIdentifiers().get(0).getValue(), "lizport");
        assertEquals(location.getAka().get(0).getValue(), "Elizabeth");
        assertEquals(location.getFunctions().get(0).getFunctionCode(), "port");
    }

    /**
     * Unit test for getting location by Standard Name
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getLocation() throws IOException, ParseException {
        String id = UUID.randomUUID().toString();

        persistenceLayer.addNewLocation(new Location().setId(id)
                .setStandardName("Location"));

        List<Location> location = persistenceLayer.getLocation("Location", 10, "Ascending", "Country");
        assertEquals(location.get(0).getStandardName(), "Location");
    }

    /**
     * Guice Configuration
     */
    private static class MyModule extends AbstractModule {

        protected void configure() {

            bind(ILocationDao.class).to(LocationDaoImpl.class);

            MapBinder<Class, IMyBatisQueryBuilder> myBatisQueryBuilderMap = MapBinder.newMapBinder(binder(), Class.class, IMyBatisQueryBuilder.class);
            myBatisQueryBuilderMap.addBinding(NetworkParticipant.class).to(NetworkParticipantMyBatisQueryBuilder.class);
            myBatisQueryBuilderMap.addBinding(Country.class).to(CountryMyBatisQueryBuilder.class);
            myBatisQueryBuilderMap.addBinding(Subdivision.class).to(SubdivisionMyBatisQueryBuilder.class);
            myBatisQueryBuilderMap.addBinding(Location.class).to(LocationMyBatisQueryBuilder.class);

            bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Country>>() {
            }).to(new TypeLiteral<TransactWithSQL<Country>>() {
            });

            bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Subdivision>>() {
            }).to(new TypeLiteral<TransactWithSQL<Subdivision>>() {
            });

            bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Location>>() {
            }).to(new TypeLiteral<TransactWithSQL<Location>>() {
            });

/*
            bind(ITransact.class).to(FakeMongoTransact.class);

            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

            bind(ILocationDao.class).to(LocationDaoImpl.class);
            bind(ILocationResource.class).to(LocationResource.class);

            bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Location>>() {
            }).to(new TypeLiteral<TransactWithDocument<Location>>() {
            });
            MapBinder<Class, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), Class.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(NetworkParticipant.class).to(NetworkParticipantItemBuilder.class);
            myBinder.addBinding(Country.class).to(CountryItemBuilder.class);
            myBinder.addBinding(Subdivision.class).to(SubdivisionItemBuilder.class);
            myBinder.addBinding(Location.class).to(LocationItemBuilder.class);
*/

        }
    }
}

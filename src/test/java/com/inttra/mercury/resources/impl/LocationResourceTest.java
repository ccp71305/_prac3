package com.inttra.mercury.resources.impl;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.AppInjectorTest;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.transact.TransactWithDocument;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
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
import com.inttra.mercury.persistence.ILocationDao;
import com.inttra.mercury.persistence.impl.LocationDaoImpl;
import com.inttra.mercury.resources.ILocationResource;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test Class for Location Resource
 * Created by rnd001 on 2/23/2017.
 */
@Category(IntegrationTest.class)
public class LocationResourceTest {

    private static final ILocationDao mockLocationDao = mock(LocationDaoImpl.class);

    private static ILocationResource instance;

    private static final String SAMPLE_UUID_STRING = "2640e74a-9217-40d5-a5c3-114e70b86aef";
    private static final String identifier_id = UUID.randomUUID().toString();
    private static final String aka_id = UUID.randomUUID().toString();

    private static Location expectedLocationResult = null;
    private static List<Location> expectedLocationResultArray = null;

    @BeforeClass
    public static void before() {
        //NOTE: Using generic Test AppInjector for Guice Configurations
        // If different injector config needed for tests - create different injector here...
        final Injector injector = Guice.createInjector(new AppInjectorTest());
//        instance = injector.getInstance(ILocationResource.class);

        instance = new LocationResource(mockLocationDao);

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

        expectedLocationResult = new Location().setId(SAMPLE_UUID_STRING)
              .setStandardName("Elizabeth Port")
              .setCountryReference("123")
              .setSubdivisionReference("456")
              .setStatus("active")
              .setIdentifiers(identifierList)
              .setAka(akaList).setFunctions(functionList);

        expectedLocationResultArray = new ArrayList<Location>();
        expectedLocationResultArray.add(expectedLocationResult);
        expectedLocationResultArray.add(expectedLocationResult);

        try {
            when(mockLocationDao.getLocationById(eq(SAMPLE_UUID_STRING)))
                  .thenReturn(expectedLocationResult);
            when(mockLocationDao.getLocation(eq(expectedLocationResult.getStandardName()),
                  eq(expectedLocationResult.getCountryReference()),
                  eq(expectedLocationResult.getSubdivisionReference()), eq(10), eq("Ascending")))
                  .thenReturn(expectedLocationResultArray);
            when(mockLocationDao.addNewLocation(eq(expectedLocationResult)))
                  .thenReturn(expectedLocationResult);
        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void addNewLocation() throws Exception {
        Location location = instance.addNewLocation(expectedLocationResult);
        assertEquals(location.getStandardName(), "Elizabeth Port");
    }

    @Test
    public void getLocationById() throws Exception {
        Location location = new Location().setId(SAMPLE_UUID_STRING)
                .setStandardName("Elizabeth Port");
        assertEquals(location.getStandardName(), "Elizabeth Port");
    }

    @Test
    public void getLocation() throws Exception {
        List<Location> location = instance.getLocation("Elizabeth Port", "123", "456", 10, "Ascending");
        assertEquals(location.get(0).getStandardName(), "Elizabeth Port");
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
            MapBinder<Class, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), Class.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(NetworkParticipant.class).to(NetworkParticipantItemBuilder.class);
            myBinder.addBinding(Country.class).to(CountryItemBuilder.class);
            myBinder.addBinding(Subdivision.class).to(SubdivisionItemBuilder.class);
            myBinder.addBinding(Location.class).to(LocationItemBuilder.class);

        }
    }

}
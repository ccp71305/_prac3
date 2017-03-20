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
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.model.subdivision.SubdivisionIdentifierType;
import com.inttra.mercury.persistence.ISubdivisionDao;
import com.inttra.mercury.persistence.impl.SubdivisionDaoImpl;
import com.inttra.mercury.resources.ISubdivisionResource;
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
 * Test Class for Subdivision Resource
 * Created by rnd001 on 2/23/2017.
 */
@Category(IntegrationTest.class)
public class SubdivisionResourceTest {


    private static final ISubdivisionDao mockSubdivisionDao = mock(ISubdivisionDao.class);


    private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
    private static final String identifier_id = UUID.randomUUID().toString();
    private static final String aka_id = UUID.randomUUID().toString();

    private static ISubdivisionResource instance;

    private static Subdivision expectedSubdivisionResult = null;
    private static List<Subdivision> expectedSubdivisionResultArray = null;

    @BeforeClass
    public static void before() {
        //NOTE: Using generic Test AppInjector for Guice Configurations
        // If different injector config needed for tests - create different injector here...
        final Injector injector = Guice.createInjector(new AppInjectorTest());
//        instance = injector.getInstance(ISubdivisionResource.class);
        instance = new SubdivisionResource(mockSubdivisionDao);

        Identifier<SubdivisionIdentifierType> subdivisionIdentifierTypeIdentifier = new Identifier<SubdivisionIdentifierType>();
        subdivisionIdentifierTypeIdentifier.setId(identifier_id).setValue("NJ").setType(SubdivisionIdentifierType.ISO3166_2);

        List<Identifier<SubdivisionIdentifierType>> identifierList = new ArrayList<Identifier<SubdivisionIdentifierType>>();
        identifierList.add(subdivisionIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setId(aka_id).setValue("New J").setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        expectedSubdivisionResult = new Subdivision().setId(SAMPLE_UUID_STRING)
              .setStandardName("New Jersey")
              .setStatus("active")
              .setIdentifiers(identifierList)
              .setAka(akaList);

        expectedSubdivisionResultArray = new ArrayList<Subdivision>();
        expectedSubdivisionResultArray.add(expectedSubdivisionResult);
        expectedSubdivisionResultArray.add(expectedSubdivisionResult);

        try {
            when(mockSubdivisionDao.getSubdivisionById(eq(SAMPLE_UUID_STRING)))
                  .thenReturn(expectedSubdivisionResult);
            when(mockSubdivisionDao.getSubdivision(eq(expectedSubdivisionResult.getStandardName())))
                  .thenReturn(expectedSubdivisionResultArray);
            when(mockSubdivisionDao.addNewSubdivision(eq(expectedSubdivisionResult)))
                  .thenReturn(expectedSubdivisionResult);
        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void addNewSubdivision() throws Exception {
        Subdivision subdivision = instance.addNewSubdivision(expectedSubdivisionResult);
        assertEquals(subdivision.getStandardName(), "New Jersey");
    }

    @Test
    public void getSubdivisionById() throws Exception {
        Subdivision subdivision = (Subdivision) instance.getSubdivisionById(SAMPLE_UUID_STRING);
        assertEquals(subdivision.getStandardName(), "New Jersey");
    }

    @Test
    public void getSubdivision() throws Exception {
        List<Subdivision> subdivision = instance.getSubdivision("New Jersey");
        assertEquals(subdivision.get(0).getStandardName(), "New Jersey");
    }

    /**
     * Guice Setup
     */
    private static class MyModule extends AbstractModule {
        protected void configure() {
            bind(ISubdivisionResource.class).to(SubdivisionResource.class);
            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

            bind(ISubdivisionDao.class).to(SubdivisionDaoImpl.class);
            bind(new TypeLiteral<ITransact<Subdivision>>() {}).to(new TypeLiteral<TransactWithDocument<Subdivision>>() {});
            MapBinder<Class, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), Class.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(NetworkParticipant.class).to(NetworkParticipantItemBuilder.class);
            myBinder.addBinding(Country.class).to(CountryItemBuilder.class);
            myBinder.addBinding(Subdivision.class).to(SubdivisionItemBuilder.class);
            myBinder.addBinding(Location.class).to(LocationItemBuilder.class);

        }
    }

}
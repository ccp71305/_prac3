package com.inttra.mercury.resources;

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
import com.inttra.mercury.country.model.Country;
import com.inttra.mercury.location.model.Location;
import com.inttra.mercury.subdivision.model.Subdivision;
import com.inttra.mercury.subdivision.model.SubdivisionIdentifierType;
import com.inttra.mercury.subdivision.persistence.SubdivisionDao;
import com.inttra.mercury.subdivision.resources.SubdivisionResource;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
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


    private static final SubdivisionDao mockSubdivisionDao = mock(SubdivisionDao.class);


    private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
    private static final String identifier_id = UUID.randomUUID().toString();
    private static final String aka_id = UUID.randomUUID().toString();

    private static SubdivisionResource instance;

    private static Subdivision expectedSubdivisionResult = null;
    private static List<Subdivision> expectedSubdivisionResultList = null;

    @BeforeClass
    public static void before() throws IOException {
        //NOTE: Using generic Test AppInjector for Guice Configurations
        // If different injector config needed for tests - create different injector here...
        final Injector injector = Guice.createInjector(new AppInjectorTest());
//        instance = injector.getInstance(ISubdivisionResource.class);
        instance = new SubdivisionResource(mockSubdivisionDao);

        Identifier<SubdivisionIdentifierType> subdivisionIdentifierTypeIdentifier = new Identifier<SubdivisionIdentifierType>();
        subdivisionIdentifierTypeIdentifier.setId(identifier_id);
        subdivisionIdentifierTypeIdentifier.setValue("NJ");
        subdivisionIdentifierTypeIdentifier.setType(SubdivisionIdentifierType.ISO3166_2);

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

        expectedSubdivisionResultList = new ArrayList<Subdivision>();
        expectedSubdivisionResultList.add(expectedSubdivisionResult);
        expectedSubdivisionResultList.add(expectedSubdivisionResult);

        when(mockSubdivisionDao.getSubdivisionById(eq(SAMPLE_UUID_STRING)))
              .thenReturn(expectedSubdivisionResult);
        when(mockSubdivisionDao.getSubdivision(eq(expectedSubdivisionResult.getStandardName())))
              .thenReturn(expectedSubdivisionResultList);
        when(mockSubdivisionDao.addNewSubdivision(eq(expectedSubdivisionResult)))
              .thenReturn(expectedSubdivisionResult);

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
            bind(SubdivisionResource.class).to(SubdivisionResource.class);
            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

            bind(new TypeLiteral<ITransact<Subdivision>>() {}).to(new TypeLiteral<TransactWithDocument<Subdivision>>() {});
        }
    }

}
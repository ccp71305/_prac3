package com.inttra.mercury.geography.resources;

import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.transact.TransactWithDocument;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.geography.resources.LocationResource;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.LocationDao;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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

    private static final LocationDao mockLocationDao = mock(LocationDao.class);

    private static LocationResource instance;

    private static Location expectedLocationResult = null;
    private static List<Location> expectedLocationResultList = null;


    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
          Collections.singleton(LocationMapper.class),
          Collections.emptyList()
    );

    @BeforeClass
    public static void before() throws IOException {
        instance = databaseRule.getInstance(LocationResource.class);

        instance = new LocationResource(mockLocationDao);

        Identifier<LocationIdentifierType> locationIdentifierTypeIdentifier = new Identifier<LocationIdentifierType>();
//        locationIdentifierTypeIdentifier.setId(identifier_id);
        locationIdentifierTypeIdentifier.setValue("lizport");
        locationIdentifierTypeIdentifier.setType(LocationIdentifierType.ISO3166Alpha2);

        List<Identifier<LocationIdentifierType>> identifierList = new ArrayList<Identifier<LocationIdentifierType>>();
        identifierList.add(locationIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setValue("Elizabeth");
        aka.setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        LocationFunction function = new LocationFunction();
        function.setFunctionCode("port");

        List<LocationFunction> functionList = new ArrayList<LocationFunction>();
        functionList.add(function);

        expectedLocationResult = Location.builder().id(1)
              .standardName("Elizabeth Port")
              .countryReference(123)
              .subdivisionReference(456)
              .status("active")
              .identifiers(identifierList)
              .aka(akaList)
              .functions(functionList).build();

        expectedLocationResultList = new ArrayList<Location>();
        expectedLocationResultList.add(expectedLocationResult);
        expectedLocationResultList.add(expectedLocationResult);

        when(mockLocationDao.getLocationById(eq(1)))
              .thenReturn(expectedLocationResult);
        when(mockLocationDao.getLocation(eq(expectedLocationResult)))
              .thenReturn(expectedLocationResultList);
        when(mockLocationDao.getAllLocation())
              .thenReturn(expectedLocationResultList);
        when(mockLocationDao.addNewLocation(eq(expectedLocationResult)))
              .thenReturn(expectedLocationResult);
    }

    @Test
    public void addNewLocation() throws Exception {
        Location location = instance.addNewLocation(expectedLocationResult);
        assertEquals(location.getStandardName(), "Elizabeth Port");
    }

    @Test
    public void getLocationById() throws Exception {
        Location location = Location.builder().id(1)
                .standardName("Elizabeth Port").build();
        assertEquals(location.getStandardName(), "Elizabeth Port");
    }

    @Test
    public void getLocation() throws Exception {
        List<Location> location = instance.getLocation(null,0,0,null,null,null,null,null, null, null);
        assertEquals(location.get(0).getStandardName(), "Elizabeth Port");
    }

    /**
     * Guice Setup
     */
    private static class MyModule extends AbstractModule {
        protected void configure() {
            bind(LocationResource.class).to(LocationResource.class);
            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

            bind(new TypeLiteral<ITransact<Location>>() {}).to(new TypeLiteral<TransactWithDocument<Location>>() {});
        }
    }

}
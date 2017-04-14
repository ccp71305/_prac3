package com.inttra.mercury.persistence;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.AppInjectorTest;
import com.inttra.mercury.base.IntegrationTest;

import com.inttra.mercury.location.persistence.LocationDao;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.location.model.Location;
import com.inttra.mercury.location.model.LocationFunction;
import com.inttra.mercury.location.model.LocationIdentifierType;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;


/**
 * LocationDaoTest - Test for Location resource persistence via ILocationDao
 */
@Category(IntegrationTest.class)
public class LocationDaoTest {

    private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
    private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);
    private static LocationDao persistenceLayer;

    @BeforeClass
    public static void before() {
        //NOTE: Using generic Test AppInjector for Guice Configurations
        // If different injector config needed for tests - create different injector here...
        final Injector injector = Guice.createInjector(new AppInjectorTest());
        persistenceLayer = injector.getInstance(LocationDao.class);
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
        locationIdentifierTypeIdentifier.setId(identifier_id);
        locationIdentifierTypeIdentifier.setValue("lizport");
        locationIdentifierTypeIdentifier.setType(LocationIdentifierType.ISO3166Alpha2);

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

        persistenceLayer.addNewLocation(Location.builder().id(id)
              .standardName("Elizabeth Port")
              .status("active")
              .identifiers(identifierList)
              .aka(akaList)
              .functions(functionList).build()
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
        locationIdentifierTypeIdentifier.setId(identifier_id);
        locationIdentifierTypeIdentifier.setValue("lizport");
        locationIdentifierTypeIdentifier.setType(LocationIdentifierType.ISO3166Alpha2);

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

        persistenceLayer.addNewLocation(Location.builder().id(id)
              .standardName("Elizabeth Port")
              .status("active")
              .identifiers(identifierList)
              .aka(akaList)
              .functions(functionList).build()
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

        persistenceLayer.addNewLocation(Location.builder().id(id).standardName("Location").build());

        List<Location> location = persistenceLayer.getLocation("Location", null, null, 10, "Ascending");
        assertEquals(location.get(0).getStandardName(), "Location");
    }

}

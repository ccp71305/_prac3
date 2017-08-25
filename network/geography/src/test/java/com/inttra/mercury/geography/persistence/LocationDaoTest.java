package com.inttra.mercury.geography.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;


/**
 * LocationDaoTest - Test for Location resource persistence via ILocationDao
 */
@Category(IntegrationTest.class)
public class LocationDaoTest {

    public static final int COUNTRY_REFERENCE = 2072;
    private static LocationDao persistenceLayer;
    private static List<Integer> locationIds = null;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(LocationMapper.class),
            Collections.emptyList(),
            ServiceName.GEOGRAPHY
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(LocationDao.class);
        locationIds = new ArrayList<>();
    }

    @AfterClass
    public static void after() {
        for (Integer locationId : locationIds) {
            persistenceLayer.deleteLocation(locationId);
        }
    }

    /**
     * Unit test for adding new Location & Get Location by Id
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void addNewLocation() throws IOException, ParseException {
        GeographyIdentifier<LocationIdentifierType> locationIdentifierTypeIdentifier = new GeographyIdentifier<LocationIdentifierType>();
        locationIdentifierTypeIdentifier.setValue("lizport");
        locationIdentifierTypeIdentifier.setType(LocationIdentifierType.UNLOCODE);

        List<GeographyIdentifier<LocationIdentifierType>> identifierList = new ArrayList<>();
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

        Location location1 = persistenceLayer.addNewLocation(Location.builder()
              .countryReference(COUNTRY_REFERENCE)
              .standardName("Elizabeth Port")
              .status("active")
              .identifiers(identifierList)
              .aka(akaList)
              .functions(functionList).build()
        );

        locationIds.add(location1.getId());

        Location location = (Location) persistenceLayer.getLocationById(location1.getId());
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
        Location location1 = persistenceLayer.addNewLocation(Location.builder().standardName("Location").countryReference(COUNTRY_REFERENCE).subdivisionReference(1).build());

        locationIds.add(location1.getId());

        List<Location> location = persistenceLayer.getLocation(Location.builder().standardName("Location").build());
        assertEquals(location.get(0).getStandardName(), "Location");
    }

    @Test
    public void updateNewLocation() throws IOException, ParseException {
        GeographyIdentifier<LocationIdentifierType> locationIdentifierTypeIdentifier = new GeographyIdentifier<LocationIdentifierType>();
        locationIdentifierTypeIdentifier.setValue("lizport");
        locationIdentifierTypeIdentifier.setType(LocationIdentifierType.UNLOCODE);

        List<GeographyIdentifier<LocationIdentifierType>> identifierList = new ArrayList<>();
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

        Location location1 = persistenceLayer.addNewLocation(Location.builder()
              .countryReference(COUNTRY_REFERENCE)
              .subdivisionReference(1)
              .standardName("Elizabeth Port")
              .status("active")
              .identifiers(identifierList)
              .aka(akaList)
              .functions(functionList).build()
        );

        locationIds.add(location1.getId());

        location1.setStandardName("Liberty Port");

        Location location = persistenceLayer.upsertLocation(location1);
        assertEquals(location.getStandardName(), "Liberty Port");
        assertEquals(location.getIdentifiers().size(), 1);
        assertEquals(location.getAka().size(), 1);
        assertEquals(location.getFunctions().size(), 1);
        assertEquals(location.getIdentifiers().get(0).getValue(), "lizport");
        assertEquals(location.getAka().get(0).getValue(), "Elizabeth");
        assertEquals(location.getFunctions().get(0).getFunctionCode(), "port");
    }

    @Test
    public void deleteLocation() throws IOException, ParseException {
        Location location1 = persistenceLayer.addNewLocation(Location.builder().standardName("Location").countryReference(COUNTRY_REFERENCE).subdivisionReference(1).build());

        int result = persistenceLayer.deleteLocation(location1.getId());
        assertEquals(1, result);
    }

}

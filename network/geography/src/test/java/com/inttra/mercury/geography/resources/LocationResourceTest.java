package com.inttra.mercury.geography.resources;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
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
            Collections.emptyList(),
            ServiceName.GEOGRAPHY
    );

    @BeforeClass
    public static void before() throws IOException {
        instance = databaseRule.getInstance(LocationResource.class);

        instance = new LocationResource(mockLocationDao);

        GeographyIdentifier<LocationIdentifierType> locationIdentifierTypeIdentifier = new GeographyIdentifier<LocationIdentifierType>();
//        locationIdentifierTypeIdentifier.setId(identifier_id);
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
        when(mockLocationDao.getLocation(eq(Location.builder().standardName(expectedLocationResult.getStandardName()).aka(new ArrayList<>()).identifiers(new ArrayList<>()).build())))
              .thenReturn(expectedLocationResultList);
    }

    @Test
    public void addNewLocation() throws Exception {
        Location location = instance.addNewLocation(expectedLocationResult);
        assertEquals(location.getStandardName(), "Elizabeth Port");
    }

    @Test
    public void getLocationById() throws Exception {

        Location location = instance.addNewLocation(expectedLocationResult);
        Location location1 = instance.getLocationById(expectedLocationResult.getId());

        assertEquals(location1.getStandardName(), "Elizabeth Port");
    }

    @Test
    public void getLocation() throws Exception {

        Location location = instance.addNewLocation(expectedLocationResult);

        List<Location> location1 = instance.getLocation(location.getStandardName(),0,0,null,null,null, null, null);
        assertEquals(location1.get(0).getStandardName(), "Elizabeth Port");
    }

}
package com.inttra.mercury.geography.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.geography.model.*;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.GeographyMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;


/**
 * GeographyDaoTest - Test for Location resource persistence
 */
@Category(IntegrationTest.class)
public class GeographyDaoTest {

    private static GeographyDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(
                    GeographyMapper.class,
                    LocationMapper.class,
                    SubdivisionMapper.class,
                    CountryMapper.class
            ),
          Collections.emptyList()
    );
    private static CountryMapper countryMapper;
    private static SubdivisionMapper subMapper;
    private static LocationMapper locMapper;
    private static Map<Integer, Location> locations = new HashMap();
    private static Country testCountry;
    private static Subdivision testSubDiv;

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(GeographyDao.class);
        countryMapper = databaseRule.getInstance(CountryMapper.class);
        subMapper = databaseRule.getInstance(SubdivisionMapper.class);
        locMapper = databaseRule.getInstance(LocationMapper.class);

        testCountry = Country
                .builder()
                .standardName("Westeros")
                .build();

        countryMapper.insert(testCountry);

        testSubDiv = Subdivision
                .builder()
                .standardName("Seven Kingdoms")
                .countryReference(testCountry.getId())
                .build();

        subMapper.insert(testSubDiv);

        String[] names = new String[] {"King's Landing", "Dorne", "Winterfell", "Eyrie", "Harrenhall", "Storm's End", "Highgarden"};

        List<Location> locs = Arrays.stream(names).map(name -> {
            return Location
                    .builder()
                    .standardName(name)
                    .countryReference(testCountry.getId())
                    .subdivisionReference(testSubDiv.getId())
                    .build();
        }).collect(Collectors.toList());

        for (Location loc : locs) {
            locMapper.insert(loc);
            locations.put(loc.getId(), loc);
        }
    }

    @AfterClass
    public static void after() {
        locations.forEach((k,v) -> locMapper.delete(k));
        subMapper.delete(testSubDiv.getId());
        countryMapper.delete(testCountry.getId());
    }

     /**
     * Unit test for getting location by Standard Name
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getLocation() throws IOException, ParseException {
        List<Geography> geographies = persistenceLayer.getAllGeography();
        assertEquals(locations.size(), geographies.size());
        geographies.forEach(geo -> {
            Location loc = locations.get(geo.getLocationId());
            assertNotNull(loc);
            assertEquals(loc.getId(), geo.getLocationId());
            assertEquals(loc.getStandardName(), geo.getLocationName());
            assertEquals(testSubDiv.getStandardName(), geo.getSubdivisionName());
            assertEquals(testCountry.getStandardName(), geo.getCountryName());
        });
    }


}

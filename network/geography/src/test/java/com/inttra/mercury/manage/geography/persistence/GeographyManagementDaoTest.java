package com.inttra.mercury.manage.geography.persistence;


import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapperReadOnly;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyManagementMapper;
import com.inttra.mercury.model.Aka;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertTrue;

@Category(IntegrationTest.class)
public class GeographyManagementDaoTest {

    public static final int COUNTRY_REFERENCE = 2072;

    private static GeographyManagementDao geographyManagementDao;
    private static CountryDao countryDao;
    private static SubdivisionDao subdivisionDao;
    private static LocationDao locationDao;
    private static List<Integer> countryIds = null;
    private static List<Integer> subdivisionIds = null;
    private static List<Integer> locationIds = null;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(GeographyManagementMapper.class,
                          CountryMapper.class, CountryMapperReadOnly.class,
                          SubdivisionMapper.class,
                          LocationMapper.class),
            Collections.emptyList(),
            ServiceName.GEOGRAPHY
    );

    @BeforeClass
    public static void before() {
        geographyManagementDao = databaseRule.getInstance(GeographyManagementDao.class);
        countryDao = databaseRule.getInstance(CountryDao.class);
        subdivisionDao = databaseRule.getInstance(SubdivisionDao.class);
        locationDao = databaseRule.getInstance(LocationDao.class);
        countryIds = new ArrayList<>();
        subdivisionIds = new ArrayList<>();
        locationIds = new ArrayList<>();
    }

    @AfterClass
    public static void after() {
        for (Integer countryId : countryIds) {
            countryDao.deleteCountry(countryId);
        }
        for (Integer subdivisionId : subdivisionIds) {
            subdivisionDao.deleteSubdivision(subdivisionId);
        }
        for (Integer locationId : locationIds) {
            locationDao.deleteLocation(locationId);
        }
    }

    @Test
    public void getAllCountries() throws IOException {
        List<CountryDetail> preTestCountries = geographyManagementDao.getAllCountry();
        GeographyIdentifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new GeographyIdentifier<CountryIdentifierType>();
        countryIdentifierTypeIdentifier.setValue("US");
        countryIdentifierTypeIdentifier.setType(CountryIdentifierType.ISOAlpha2);

        List<GeographyIdentifier<CountryIdentifierType>> identifierList = new ArrayList<>();
        identifierList.add(countryIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setValue("USA");
        aka.setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        Country country1 = countryDao.addNewCountry(Country.builder()
                                                                  .standardName("Country 1")
                                                                  .status("active")
                                                                  .identifiers(identifierList)
                                                                  .aka(akaList).build()
        );

        countryIds.add(country1.getId());

        Country country2 = countryDao.addNewCountry(Country.builder()
                                                                  .standardName("Country 2")
                                                                  .status("active")
                                                                  .identifiers(identifierList)
                                                                  .aka(akaList).build()
        );

        countryIds.add(country2.getId());

        List<CountryDetail> countries = geographyManagementDao.getAllCountry();
        assertTrue(countries.size() > preTestCountries.size());
        assertTrue(preTestCountries.size() + 2 == countries.size());
    }

    @Test
    public void getAllSubDivision() throws IOException {
        List<SubdivisionDetail> preTestSubdivision = geographyManagementDao.getAllSubDivision();
        GeographyIdentifier<SubdivisionIdentifierType> subdivisionIdentifierTypeIdentifier = new GeographyIdentifier<SubdivisionIdentifierType>();
        subdivisionIdentifierTypeIdentifier.setValue("Luanda");
        subdivisionIdentifierTypeIdentifier.setType(SubdivisionIdentifierType.ISO3166_2);

        List<GeographyIdentifier<SubdivisionIdentifierType>> identifierList = new ArrayList<>();
        identifierList.add(subdivisionIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setValue("Luandaa");
        aka.setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        Subdivision subdivision1 = subdivisionDao.addNewSubdivision(Subdivision.builder()
                                                            .standardName("Subdivision 1")
                                                            .status("active")
                                                            .identifiers(identifierList)
                                                            .aka(akaList).build()
        );

        subdivisionIds.add(subdivision1.getId());

        Subdivision subdivision2 = subdivisionDao.addNewSubdivision(Subdivision.builder()
                                                                            .standardName("Subdivision 2")
                                                                            .status("active")
                                                                            .identifiers(identifierList)
                                                                            .aka(akaList).build()
        );

        subdivisionIds.add(subdivision2.getId());

        List<SubdivisionDetail> subdivisions = geographyManagementDao.getAllSubDivision();
        assertTrue(subdivisions.size() > preTestSubdivision.size());
        assertTrue(preTestSubdivision.size() + 2 == subdivisions.size());
    }


    @Test
    public void getBatchedLocations() throws IOException {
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

        Location location1 = locationDao.addNewLocation(Location.builder()
                                                                     .countryReference(COUNTRY_REFERENCE)
                                                                     .standardName("Elizabeth Port")
                                                                     .status("active")
                                                                     .identifiers(identifierList)
                                                                     .aka(akaList)
                                                                     .functions(functionList).build()
        );
        Location location2 = locationDao.addNewLocation(Location.builder()
                                                                .countryReference(COUNTRY_REFERENCE)
                                                                .standardName("Elizabeth Port")
                                                                .status("active")
                                                                .identifiers(identifierList)
                                                                .aka(akaList)
                                                                .functions(functionList).build()
        );
        Location location3 = locationDao.addNewLocation(Location.builder()
                                                                .countryReference(COUNTRY_REFERENCE)
                                                                .standardName("Elizabeth Port")
                                                                .status("active")
                                                                .identifiers(identifierList)
                                                                .aka(akaList)
                                                                .functions(functionList).build()
        );
        Location location4 = locationDao.addNewLocation(Location.builder()
                                                                .countryReference(COUNTRY_REFERENCE)
                                                                .standardName("Elizabeth Port")
                                                                .status("active")
                                                                .identifiers(identifierList)
                                                                .aka(akaList)
                                                                .functions(functionList).build()
        );
        Location location5 = locationDao.addNewLocation(Location.builder()
                                                                .countryReference(COUNTRY_REFERENCE)
                                                                .standardName("Elizabeth Port")
                                                                .status("active")
                                                                .identifiers(identifierList)
                                                                .aka(akaList)
                                                                .functions(functionList).build()
        );
        locationIds.add(location1.getId());
        locationIds.add(location2.getId());
        locationIds.add(location3.getId());
        locationIds.add(location4.getId());
        locationIds.add(location5.getId());
        List<LocationDetail> locations = geographyManagementDao.getBatchedLocations(5, 0);
        assertTrue(locations.size() == 5);
    }

}
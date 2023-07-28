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
        List<Country> countries = countryDao.getAllCountry();
        List<CountryDetail> countryDetails = geographyManagementDao.getAllCountryEmbargoed();
        assertTrue( countryDetails.size() == countries.size());
    }

    @Test
    public void getAllSubDivision() throws IOException {
        List<Subdivision> subdivisions = subdivisionDao.getAllSubdivision();
        List<SubdivisionDetail> subdivisionDetails = geographyManagementDao.getAllSubDivisionEmbargoed();
        assertTrue(subdivisions.size() == subdivisionDetails.size());
    }


    @Test
    public void getBatchedLocations() throws IOException {
        List<Location> locations = locationDao.getAllLocation();
        List<LocationDetail> locationDetails = geographyManagementDao.getBatchedLocations(5, 0);
        assertTrue(locations.size() >= locationDetails.size());
    }

}
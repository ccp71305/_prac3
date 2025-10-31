package com.inttra.mercury.manage.geography.persistence;

import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.geography.base.GeographyIntegrationTestBase;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertTrue;

@Category(IntegrationTest.class)
public class GeographyManagementDaoTest extends GeographyIntegrationTestBase {

    public static final int COUNTRY_REFERENCE = 2072;

    private GeographyManagementDao geographyManagementDao;
    private CountryDao countryDao;
    private SubdivisionDao subdivisionDao;
    private LocationDao locationDao;
    private List<Integer> countryIds = null;
    private List<Integer> subdivisionIds = null;
    private List<Integer> locationIds = null;

    @Before
    public void before() throws Exception {
        geographyManagementDao = getInstance(GeographyManagementDao.class);
        countryDao = getInstance(CountryDao.class);
        subdivisionDao = getInstance(SubdivisionDao.class);
        locationDao = getInstance(LocationDao.class);
        countryIds = new ArrayList<>();
        subdivisionIds = new ArrayList<>();
        locationIds = new ArrayList<>();
    }

    @After
    public void after() throws Exception {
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
    public void getBatchedLocations() throws IOException {
        List<Location> locations = locationDao.getAllLocation();
        List<LocationDetail> locationDetails = geographyManagementDao.getBatchedLocations(5, 0);
        assertTrue(locations.size() >= locationDetails.size());
    }

}
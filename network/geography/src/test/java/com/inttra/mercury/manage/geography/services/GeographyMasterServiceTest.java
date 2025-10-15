package com.inttra.mercury.manage.geography.services;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.CustomLocationDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapperReadOnly;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapperReadOnly;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.PartnerCustomLocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.PartnerCustomLocationMapperReadOnly;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.manage.geography.model.FunctionCode;
import com.inttra.mercury.manage.geography.model.GeoMasterDataBuilder;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.persistence.GeographyManagementDao;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyManagementMapper;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Category(IntegrationTest.class)
public class GeographyMasterServiceTest {

    private CountryDao countryDao;
    private SubdivisionDao subdivisionDao;
    private LocationDao locationDao;
    private GeographyManagementDao managementDao;
    private CustomLocationDao customLocationDao;
    private PartnerCustomLocationDao partnerCustomLocationDao;

    private GeographyMasterService masterService;

    private GeographyStagingDetail countryDetail;
    private GeographyStagingDetail subDivisionDetail;
    private GeographyStagingDetail locationDetail;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(GeographyManagementMapper.class,
                          CountryMapper.class, CountryMapperReadOnly.class,
                          SubdivisionMapper.class, LocationMapper.class,
                          CustomLocationMapper.class, CustomLocationMapperReadOnly.class,
                          PartnerCustomLocationMapper.class, PartnerCustomLocationMapperReadOnly.class),
                          Collections.emptyList(),
                          ServiceName.GEOGRAPHY
    );

    @Before
    public void setUp() throws Exception {
        countryDao = databaseRule.getInstance(CountryDao.class);
        subdivisionDao = databaseRule.getInstance(SubdivisionDao.class);
        locationDao = databaseRule.getInstance(LocationDao.class);
        managementDao = databaseRule.getInstance(GeographyManagementDao.class);
        customLocationDao = databaseRule.getInstance(CustomLocationDao.class);
        partnerCustomLocationDao = databaseRule.getInstance(PartnerCustomLocationDao.class);

        masterService = new GeographyMasterService(countryDao, subdivisionDao, locationDao, managementDao, customLocationDao, partnerCustomLocationDao);

        assignGeographyStagingDetail();
    }


    @Test
    public void testAddNewCountry() throws Exception {
        masterService.importGeographyStagingDetail(countryDetail);

        List<Country> countryList = countryDao.getAllCountry();
        boolean isCountryCreated = countryList.stream().filter(country -> country.getStandardName().equals(countryDetail.getStandardName())).findAny().isPresent();
        assertTrue(isCountryCreated);
    }

    @Test
    public void testUpdateCountry() throws Exception {
        Country country = GeoMasterDataBuilder.buildCountry(countryDetail);
        Country addedCountry = countryDao.addNewCountry(country);

        countryDetail.setGeographyActionType(GeographyActionType.UPDATE);
        countryDetail.setCountryId(addedCountry.getId());
        countryDetail.setStandardName("IndiaNew2");
        masterService.importGeographyStagingDetail(countryDetail);

        List<Country> countryList = countryDao.getAllCountry();
        boolean isCountryCreated = countryList.stream().filter(c -> c.getStandardName().equals(countryDetail.getStandardName())).findAny().isPresent();
        assertTrue(isCountryCreated);
    }

    /*@Test
    public void testDeleteCountry() throws Exception {
        countryDetail.setStandardName("Delete Country");
        Country country = GeoMasterDataBuilder.buildCountry(countryDetail);
        Country addedCountry = countryDao.addNewCountry(country);
        countryDetail.setGeographyActionType(GeographyActionType.DELETE);
        countryDetail.setCountryId(addedCountry.getId());

        masterService.importGeographyStagingDetail(countryDetail);

        List<Country> countryList = countryDao.getAllCountry();
        boolean isCountryCreated = countryList.stream().filter(c -> c.getStandardName().equals(countryDetail.getStandardName())).findAny().isPresent();
        assertFalse(isCountryCreated);
    }*/

    @Test
    public void testAddNewSubdivision() throws Exception {
        masterService.importGeographyStagingDetail(subDivisionDetail);

        List<Subdivision> subDivisionList = subdivisionDao.getAllSubdivision();
        boolean isCountryCreated = subDivisionList.stream().filter(subdivision -> subdivision.getStandardName().equals(subDivisionDetail.getStandardName())).findAny().isPresent();
        assertTrue(isCountryCreated);
    }

    @Test
    public void testUpdateSubdivision() throws Exception {
        Subdivision subdivision = GeoMasterDataBuilder.buildSubdivision(subDivisionDetail);
        Subdivision addedSubdivision = subdivisionDao.addNewSubdivision(subdivision);

        subDivisionDetail.setGeographyActionType(GeographyActionType.UPDATE);
        subDivisionDetail.setSubdivisionId(addedSubdivision.getId());
        subDivisionDetail.setStandardName("IndiaNew2");
        masterService.importGeographyStagingDetail(subDivisionDetail);

        List<Subdivision> subdivisionList = subdivisionDao.getAllSubdivision();
        boolean isCountryCreated = subdivisionList.stream().filter(c -> c.getStandardName().equals(subDivisionDetail.getStandardName())).findAny().isPresent();
        assertTrue(isCountryCreated);
    }

    /*@Test
    public void testDeleteSubdivision() throws Exception {
        subDivisionDetail.setStandardName("Delete Subdivision");
        Subdivision subdivision = GeoMasterDataBuilder.buildSubdivision(subDivisionDetail);
        Subdivision addedSubdivision = subdivisionDao.addNewSubdivision(subdivision);
        subDivisionDetail.setGeographyActionType(GeographyActionType.DELETE);
        subDivisionDetail.setSubdivisionId(addedSubdivision.getId());

        masterService.importGeographyStagingDetail(subDivisionDetail);

        List<Subdivision> subdivisionList = subdivisionDao.getAllSubdivision();
        boolean isCountryCreated = subdivisionList.stream().filter(c -> c.getStandardName().equals(subDivisionDetail.getStandardName())).findAny().isPresent();
        assertFalse(isCountryCreated);
    }*/


    @Test
    public void testAddNewLocation() throws Exception {
        countryDetail.setStandardName("Country for add location");
        Country country = GeoMasterDataBuilder.buildCountry(countryDetail);
        Country addedCountry = countryDao.addNewCountry(country);

        subDivisionDetail.setStandardName("Subdivision for add location");
        Subdivision subdivision = GeoMasterDataBuilder.buildSubdivision(subDivisionDetail);
        subdivision.setCountryReference(addedCountry.getId());
        Subdivision addedSubdivision = subdivisionDao.addNewSubdivision(subdivision);

        locationDetail.setCountryId(addedCountry.getId());
        locationDetail.setSubdivisionId(addedSubdivision.getId());

        masterService.importGeographyStagingDetail(locationDetail);

        List<Location> locationList = locationDao.getAllLocation();
        boolean isCountryCreated = locationList.stream().filter(location -> location.getStandardName().equals(locationDetail.getStandardName())).findAny().isPresent();
        assertTrue(isCountryCreated);
    }

    @Test
    public void testUpdateLocation() throws Exception {

        countryDetail.setStandardName("Country for update location");
        Country country = GeoMasterDataBuilder.buildCountry(countryDetail);
        Country addedCountry = countryDao.addNewCountry(country);

        subDivisionDetail.setStandardName("Subdivision for update location");
        Subdivision subdivision = GeoMasterDataBuilder.buildSubdivision(subDivisionDetail);
        subdivision.setCountryReference(addedCountry.getId());
        Subdivision addedSubdivision = subdivisionDao.addNewSubdivision(subdivision);

        locationDetail.setCountryId(addedCountry.getId());
        locationDetail.setSubdivisionId(addedSubdivision.getId());

        Location location = GeoMasterDataBuilder.buildLocation(locationDetail);
        Location addedLocation = locationDao.addNewLocation(location);

        locationDetail.setGeographyActionType(GeographyActionType.UPDATE);
        locationDetail.setLocationId(addedLocation.getId());
        locationDetail.setStandardName("IndiaNew2");
        masterService.importGeographyStagingDetail(locationDetail);

        List<Location> locationList = locationDao.getAllLocation();
        boolean isCountryCreated = locationList.stream().filter(c -> c.getStandardName().equals(locationDetail.getStandardName())).findAny().isPresent();
        assertTrue(isCountryCreated);
    }

    /*@Test
    public void testDeleteLocation() throws Exception {
        countryDetail.setStandardName("Country for delete location");
        Country country = GeoMasterDataBuilder.buildCountry(countryDetail);
        Country addedCountry = countryDao.addNewCountry(country);

        subDivisionDetail.setStandardName("Subdivision for delete location");
        Subdivision subdivision = GeoMasterDataBuilder.buildSubdivision(subDivisionDetail);
        subdivision.setCountryReference(addedCountry.getId());
        Subdivision addedSubdivision = subdivisionDao.addNewSubdivision(subdivision);

        locationDetail.setCountryId(addedCountry.getId());
        locationDetail.setSubdivisionId(addedSubdivision.getId());
        locationDetail.setStandardName("Delete Location");

        Location location = GeoMasterDataBuilder.buildLocation(locationDetail);
        Location addedLocation = locationDao.addNewLocation(location);
        locationDetail.setGeographyActionType(GeographyActionType.DELETE);
        locationDetail.setLocationId(addedLocation.getId());

        masterService.importGeographyStagingDetail(locationDetail);

        List<Location> locationList = locationDao.getAllLocation();
        boolean isLocationCreated = locationList.stream().filter(c -> c.getStandardName().equals(locationDetail.getStandardName())).findAny().isPresent();
        assertFalse(isLocationCreated);
    }*/

    private void assignGeographyStagingDetail() throws IOException {
        countryDetail = GeographyStagingDetail.builder()
                .countryId(7000)
                .standardName("IndiaNew1")
                .status("active")
                .identifiers(Arrays.asList(
                        new GeographyIdentifier[]{
                                GeographyIdentifier.builder()
                                        .type(CountryIdentifierType.ISOAlpha2.name())
                                        .value("AD")
                                        .build()
                        }))
                .alternateNames(Arrays.asList(new String[]{"IndiaNew1AKA"}))
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PROCESSING)
                .geographyType(GeographyType.Country)
                .fileName("SampleUpload-2023061790506.xlsx")
                .fileId(111)
                .importFileLocation("importFiles/2023/SampleUpload-2023061790506.xlsx")
                .build();

        subDivisionDetail = GeographyStagingDetail.builder()
                .subdivisionId(8000)
                .countryId(7000)
                .standardName("GujaratNew")
                .status("active")
                .identifiers(Arrays.asList(
                        new GeographyIdentifier[]{
                                GeographyIdentifier.builder()
                                        .type(SubdivisionIdentifierType.ISO3166_2.name())
                                        .value("HUI")
                                        .build()
                        }))
                .alternateNames(Arrays.asList(new String[]{"GujaratNewAKA"}))
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PROCESSING)
                .geographyType(GeographyType.Subdivision)
                .fileName("SampleUpload-2023061790506.xlsx")
                .fileId(111)
                .importFileLocation("importFiles/2023/SampleUpload-2023061790506.xlsx")
                .build();

        locationDetail = GeographyStagingDetail.builder()
                .locationId(700000)
                .countryId(7000)
                .subdivisionId(8000)
                .standardName("RajkotNew")
                .status("active")
                .identifiers(Arrays.asList(
                        new GeographyIdentifier[]{
                                GeographyIdentifier.builder()
                                        .type(LocationIdentifierType.ISO3166Alpha2.name())
                                        .value("784")
                                        .build()
                        }))
                .alternateNames(Arrays.asList(new String[]{"RajkotNewAKA"}))
                .functionCodes(Arrays.asList(new FunctionCode[]{FunctionCode.RailTerminal}))
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PROCESSING)
                .geographyType(GeographyType.Location)
                .fileName("SampleUpload-2023061790506.xlsx")
                .fileId(111)
                .importFileLocation("importFiles/2023/SampleUpload-2023061790506.xlsx")
                .build();
    }
}
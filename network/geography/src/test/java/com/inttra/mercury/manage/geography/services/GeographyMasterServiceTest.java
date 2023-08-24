package com.inttra.mercury.manage.geography.services;

import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.manage.geography.model.FunctionCode;
import com.inttra.mercury.manage.geography.model.GeoMasterDataBuilder;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.persistence.GeographyManagementDao;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GeographyMasterServiceTest {

    private CountryDao countryDao;
    private SubdivisionDao subdivisionDao;
    private LocationDao locationDao;
    private GeographyManagementDao managementDao;

    private GeographyMasterService masterService;

    private GeographyStagingDetail countryDetail;
    private GeographyStagingDetail subDivisionDetail;
    private GeographyStagingDetail locationDetail;

    private Country country;
    private Subdivision subdivision;
    private Location location;

    @Before
    public void setUp() throws Exception {
        countryDao = mock(CountryDao.class);
        subdivisionDao = mock(SubdivisionDao.class);
        locationDao = mock(LocationDao.class);
        managementDao = mock(GeographyManagementDao.class);

        masterService = new GeographyMasterService(countryDao, subdivisionDao, locationDao, managementDao);

        assignGeographyStagingDetail();
    }


    @Test
    public void testAddNewCountry() throws IOException {
        when(countryDao.addNewCountry(country)).thenReturn(country);
        boolean result = masterService.importGeographyStagingDetail(countryDetail);
        assertEquals(result, true);
    }

    @Test
    public void testUpdateCountry() throws IOException {
        countryDetail.setGeographyActionType(GeographyActionType.UPDATE);
        when(countryDao.upsertCountry(country)).thenReturn(country);
        boolean result = masterService.importGeographyStagingDetail(countryDetail);
        assertEquals(result, true);
    }

    @Test
    public void testDeleteCountry() throws IOException {
        countryDetail.setGeographyActionType(GeographyActionType.DELETE);
        when(countryDao.deleteCountry(country.getId())).thenReturn(1);
        boolean result = masterService.importGeographyStagingDetail(countryDetail);
        assertEquals(result, true);
    }


    @Test
    public void testAddNewSubdivision() throws IOException {
        when(subdivisionDao.addNewSubdivision(subdivision)).thenReturn(subdivision);
        boolean result = masterService.importGeographyStagingDetail(subDivisionDetail);
        assertEquals(result, true);
    }

    @Test
    public void testUpdateSubdivision() throws IOException {
        subDivisionDetail.setGeographyActionType(GeographyActionType.UPDATE);
        when(subdivisionDao.upsertSubdivision(subdivision)).thenReturn(subdivision);
        boolean result = masterService.importGeographyStagingDetail(subDivisionDetail);
        assertEquals(result, true);
    }

    @Test
    public void testDeleteSubdivision() throws IOException {
        subDivisionDetail.setGeographyActionType(GeographyActionType.DELETE);
        when(subdivisionDao.deleteSubdivision(subdivision.getId())).thenReturn(1);
        boolean result = masterService.importGeographyStagingDetail(subDivisionDetail);
        assertEquals(result, true);
    }


    @Test
    public void testAddNewLocation() throws IOException {
        when(locationDao.addNewLocation(location)).thenReturn(location);
        boolean result = masterService.importGeographyStagingDetail(locationDetail);
        assertEquals(result, true);
    }

    @Test
    public void testUpdateLocation() throws IOException {
        locationDetail.setGeographyActionType(GeographyActionType.UPDATE);
        when(locationDao.upsertLocation(location)).thenReturn(location);
        boolean result = masterService.importGeographyStagingDetail(locationDetail);
        assertEquals(result, true);
    }

    @Test
    public void testDeleteLocation() throws IOException {
        locationDetail.setGeographyActionType(GeographyActionType.DELETE);
        when(locationDao.deleteLocation(location.getId())).thenReturn(1);
        boolean result = masterService.importGeographyStagingDetail(locationDetail);
        assertEquals(result, true);
    }

    private void assignGeographyStagingDetail() {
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

        country = GeoMasterDataBuilder.buildCountry(countryDetail);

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

        subdivision = GeoMasterDataBuilder.buildSubdivision(subDivisionDetail);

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

        location = GeoMasterDataBuilder.buildLocation(locationDetail);

    }
}
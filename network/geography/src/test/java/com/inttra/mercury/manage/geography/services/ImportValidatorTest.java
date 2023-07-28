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
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

import static junit.framework.TestCase.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ImportValidatorTest {

    @Mock
    private  GeographyStagingDetailDao geographyStagingDetailDao;

    @Mock
    private CountryDao countryDao;

    @Mock
    private SubdivisionDao subdivisionDao;

    @Mock
    private LocationDao locationDao;

    private CountryValidator countryValidator;
    private SubdivisionValidator subdivisionValidator;
    private LocationValidator locationValidator;

    private ImportValidator importValidator;

    @Before
    public void setUp() {
        countryValidator = new CountryValidator(countryDao, geographyStagingDetailDao);
        subdivisionValidator = new SubdivisionValidator(subdivisionDao, geographyStagingDetailDao);
        locationValidator = new LocationValidator(locationDao, geographyStagingDetailDao);

        importValidator = new ImportValidator(countryValidator, subdivisionValidator, locationValidator);
    }


    /**
     * Test to validate country add data flow for exiting standard name
     * expect test case passed with validation failed
     */
    @Test
    public void validateAddCountryData1() throws IOException {
        GeographyStagingDetail countryDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .standardName("Country 1")
                .geographyType(GeographyType.Country)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISOAlpha2").value("AD").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Country searchRequest = Country.builder()
                .standardName(countryDetail.getStandardName())
                .identifiers(countryDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                      (com.inttra.mercury.geography.model.GeographyIdentifier<CountryIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        Country country = Country.builder()
                .id(countryDetail.getCountryId())
                .standardName(countryDetail.getStandardName())
                .identifiers(Arrays.asList(com.inttra.mercury.geography.model.GeographyIdentifier.<CountryIdentifierType>builder()
                                                   .type(CountryIdentifierType.ISOAlpha2).value("USA").build()))
                .aka(Arrays.asList()).build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId()))
                .thenReturn(Optional.of(countryDetail));
        when(countryDao.getCountryById(countryDetail.getCountryId())).thenReturn(null);
        when(countryDao.getCountry(searchRequest)).thenReturn(Arrays.asList(new Country[]{country}));

        boolean result  = importValidator.validate(countryDetail);

        assertEquals(result, false);
        assertEquals(countryDetail.getImportStatus(), GeographyImportStatus.FAILED);
        assertEquals(countryDetail.getImportStatusReason(), Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
        verify(geographyStagingDetailDao, times(1)).getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId());
        verify(countryDao, times(1)).getCountryById(countryDetail.getCountryId());
        verify(countryDao, times(1)).getCountry(searchRequest);
    }

    /**
     * Test to validate country add data flow for exiting id
     * expect test case passed with validation failed
     */
    @Test
    public void validateAddCountryData2() throws IOException {
        GeographyStagingDetail countryDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .standardName("Country 1")
                .geographyType(GeographyType.Country)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISOAlpha2").value("AD").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Country searchRequest = Country.builder()
                .standardName(countryDetail.getStandardName())
                .identifiers(countryDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<CountryIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        Country country = Country.builder()
                .id(countryDetail.getCountryId())
                .standardName(countryDetail.getStandardName())
                .identifiers(Arrays.asList(com.inttra.mercury.geography.model.GeographyIdentifier.<CountryIdentifierType>builder()
                                                   .type(CountryIdentifierType.ISOAlpha2).value("USA").build()))
                .aka(Arrays.asList()).build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId()))
                .thenReturn(Optional.of(countryDetail));
        when(countryDao.getCountryById(countryDetail.getCountryId())).thenReturn(country);

        boolean result  = importValidator.validate(countryDetail);

        assertEquals(result, false);
        assertEquals(countryDetail.getImportStatus(), GeographyImportStatus.FAILED);
        assertEquals(countryDetail.getImportStatusReason(), Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
        verify(geographyStagingDetailDao, times(1)).getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId());
        verify(countryDao, times(1)).getCountryById(countryDetail.getCountryId());
        verify(countryDao, never()).getCountry(searchRequest);
    }

    /**
     * Test to validate country add data flow for new id
     * expect test case passed with validation passed
     */
    @Test
    public void validateAddCountryData3() throws IOException {
        GeographyStagingDetail countryDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .standardName("Country 1")
                .geographyType(GeographyType.Country)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISOAlpha2").value("AD").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Country searchRequest = Country.builder()
                .standardName(countryDetail.getStandardName())
                .identifiers(countryDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<CountryIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId()))
                .thenReturn(Optional.of(countryDetail));
        when(countryDao.getCountryById(countryDetail.getCountryId())).thenReturn(null);
        when(countryDao.getCountry(searchRequest)).thenReturn(new ArrayList<>());

        boolean result  = importValidator.validate(countryDetail);

        assertEquals(result, true);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId());
        verify(countryDao, times(1)).getCountryById(countryDetail.getCountryId());
        verify(countryDao, times(1)).getCountry(searchRequest);
    }

    /**
     * Test to validate country update data flow for exiting standard name
     * expect test case passed with validation failed
     */
    @Test
    public void validateUpdateCountryData1() throws IOException {
        GeographyStagingDetail countryDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .standardName("Country 1")
                .geographyType(GeographyType.Country)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISOAlpha2").value("AD").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.UPDATE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Country searchRequest = Country.builder()
                .standardName(countryDetail.getStandardName())
                .identifiers(countryDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<CountryIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId()))
                .thenReturn(Optional.of(countryDetail));
        when(countryDao.getCountryById(countryDetail.getCountryId())).thenReturn(null);
        when(countryDao.getCountry(searchRequest)).thenReturn(new ArrayList<>());

        boolean result  = importValidator.validate(countryDetail);

        assertEquals(result, false);
        assertEquals(countryDetail.getImportStatus(), GeographyImportStatus.FAILED);
        assertEquals(countryDetail.getImportStatusReason(), Constants.FAILED_REASON_ENTITY_NOT_FOUND);
        verify(geographyStagingDetailDao, times(1)).getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId());
        verify(countryDao, times(1)).getCountryById(countryDetail.getCountryId());
        verify(countryDao, times(1)).getCountry(searchRequest);
    }

    /**
     * Test to validate country update data flow for exiting id
     * expect test case passed with validation failed
     */
    @Test
    public void validateUpdateCountryData2() throws IOException {
        GeographyStagingDetail countryDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .standardName("Country 1")
                .geographyType(GeographyType.Country)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISOAlpha2").value("AD").build()))
                .alternateNames(null)
                .geographyActionType(GeographyActionType.UPDATE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Country searchRequest = Country.builder()
                .standardName(countryDetail.getStandardName())
                .identifiers(countryDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<CountryIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        Country country = Country.builder()
                .id(countryDetail.getCountryId())
                .standardName(countryDetail.getStandardName())
                .identifiers(countryDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<CountryIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .aka(null)
                .build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId()))
                .thenReturn(Optional.of(countryDetail));
        when(countryDao.getCountryById(countryDetail.getCountryId())).thenReturn(country);

        boolean result  = importValidator.validate(countryDetail);

        assertEquals(result, false);
        assertEquals(countryDetail.getImportStatus(), GeographyImportStatus.FAILED);
        assertEquals(countryDetail.getImportStatusReason(), Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
        verify(geographyStagingDetailDao, times(1)).getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId());
        verify(countryDao, times(1)).getCountryById(countryDetail.getCountryId());
        verify(countryDao, never()).getCountry(searchRequest);
    }

    /**
     * Test to validate country update data flow for new id
     * expect test case passed with validation passed
     */
    @Test
    public void validateUpdateCountryData3() throws IOException {
        GeographyStagingDetail countryDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .standardName("Country 1")
                .geographyType(GeographyType.Country)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISOAlpha2").value("AD").build()))
                .alternateNames(null)
                .geographyActionType(GeographyActionType.UPDATE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Country searchRequest = Country.builder()
                .standardName(countryDetail.getStandardName())
                .identifiers(countryDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<CountryIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        Country country = Country.builder()
                .id(countryDetail.getCountryId())
                .standardName(countryDetail.getStandardName())
                .identifiers(Arrays.asList(com.inttra.mercury.geography.model.GeographyIdentifier.<CountryIdentifierType>builder()
                                                   .type(CountryIdentifierType.ISOAlpha2).value("USA").build()))
                .aka(Arrays.asList()).build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId()))
                .thenReturn(Optional.of(countryDetail));
        when(countryDao.getCountryById(countryDetail.getCountryId())).thenReturn(country);

        boolean result  = importValidator.validate(countryDetail);

        assertEquals(result, true);
        verify(geographyStagingDetailDao, times(1)).getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getCountryId());
        verify(countryDao, times(1)).getCountryById(countryDetail.getCountryId());
        verify(countryDao, never()).getCountry(searchRequest);
    }


    /**
     * Test to validate country delete data flow for exiting standard name
     * expect test case passed with validation failed
     */
    @Test
    public void validateDeleteCountryData1() throws IOException {
        GeographyStagingDetail countryDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .standardName("Country 1")
                .geographyType(GeographyType.Country)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISOAlpha2").value("AD").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.DELETE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Country searchRequest = Country.builder()
                .standardName(countryDetail.getStandardName())
                .identifiers(countryDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<CountryIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId()))
                .thenReturn(Optional.of(countryDetail));
        when(countryDao.getCountryById(countryDetail.getCountryId())).thenReturn(null);
        when(countryDao.getCountry(searchRequest)).thenReturn(new ArrayList<>());

        boolean result  = importValidator.validate(countryDetail);

        assertEquals(result, false);
        assertEquals(countryDetail.getImportStatus(), GeographyImportStatus.FAILED);
        assertEquals(countryDetail.getImportStatusReason(), Constants.FAILED_REASON_ENTITY_NOT_FOUND);
        verify(geographyStagingDetailDao, times(1)).getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId());
        verify(countryDao, times(1)).getCountryById(countryDetail.getCountryId());
        verify(countryDao, times(1)).getCountry(searchRequest);
    }

    /**
     * Test to validate country delete data flow for exiting standard name
     * expect test case passed with validation passed
     */
    @Test
    public void validateDeleteCountryData2() throws IOException {
        GeographyStagingDetail countryDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .standardName("Country 1")
                .geographyType(GeographyType.Country)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISOAlpha2").value("AD").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.DELETE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Country country = Country.builder()
                .id(countryDetail.getCountryId())
                .standardName(countryDetail.getStandardName())
                .identifiers(Arrays.asList(com.inttra.mercury.geography.model.GeographyIdentifier.<CountryIdentifierType>builder()
                                                   .type(CountryIdentifierType.ISOAlpha2).value("USA").build()))
                .aka(Arrays.asList()).build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId()))
                .thenReturn(Optional.of(countryDetail));
        when(countryDao.getCountryById(countryDetail.getCountryId())).thenReturn(country);

        boolean result  = importValidator.validate(countryDetail);

        assertEquals(result, true);
        verify(geographyStagingDetailDao, times(1)).getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId());
        verify(countryDao, times(1)).getCountryById(countryDetail.getCountryId());
        verify(countryDao, never()).getCountry(any());
    }

    /**
     * Test to validate country data flow for country dao giving exception
     * expect test case passed with validation passed
     */
    @Test
    public void validateCountryData() throws IOException {
        GeographyStagingDetail countryDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .standardName("Country 1")
                .geographyType(GeographyType.Country)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISOAlpha2").value("AD").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getId()))
                .thenReturn(Optional.of(countryDetail));
        when(countryDao.getCountryById(countryDetail.getCountryId())).thenThrow(new IOException());

        boolean result  = importValidator.validate(countryDetail);

        assertEquals(result, true);
        verify(geographyStagingDetailDao, times(1)).getLatestGeographyStagingDetailByNameId(countryDetail.getGeographyType(), countryDetail.getStandardName(), countryDetail.getCountryId());
        verify(countryDao, times(1)).getCountryById(countryDetail.getCountryId());
        verify(countryDao, never()).getCountry(any());
    }

    /***********************************************************************************************************************/
    /**
     * Test to validate Subdivision add data flow for exiting standard name
     * expect test case passed with validation failed
     */
    @Test
    public void validateAddSubdivisionData1() throws IOException {
        GeographyStagingDetail subdivisionDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .standardName("Subdivision 1")
                .geographyType(GeographyType.Subdivision)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166_2").value("HUI").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Subdivision searchRequest = Subdivision.builder()
                .standardName(subdivisionDetail.getStandardName())
                .countryReference(subdivisionDetail.getCountryId())
                .identifiers(subdivisionDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<SubdivisionIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        Subdivision subdivision = Subdivision.builder()
                .id(subdivisionDetail.getSubdivisionId())
                .countryReference(subdivisionDetail.getCountryId())
                .standardName(subdivisionDetail.getStandardName())
                .identifiers(Arrays.asList(com.inttra.mercury.geography.model.GeographyIdentifier.<SubdivisionIdentifierType>builder()
                                                   .type(SubdivisionIdentifierType.ISO3166_2).value("HUI").build()))
                .aka(Arrays.asList()).build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId()))
                .thenReturn(Optional.of(subdivisionDetail));
        when(subdivisionDao.getSubdivisionById(subdivisionDetail.getCountryId())).thenReturn(null);
        when(subdivisionDao.getSubdivision(searchRequest)).thenReturn(Arrays.asList(new Subdivision[]{subdivision}));

        boolean result  = importValidator.validate(subdivisionDetail);

        assertEquals(result, false);
        assertEquals(subdivisionDetail.getImportStatus(), GeographyImportStatus.FAILED);
        assertEquals(subdivisionDetail.getImportStatusReason(), Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId());
        verify(subdivisionDao, times(1)).getSubdivisionById(subdivisionDetail.getSubdivisionId());
        verify(subdivisionDao, times(1)).getSubdivision(searchRequest);
    }

    /**
     * Test to validate Subdivision add data flow for exiting id
     * expect test case passed with validation passed
     */
    @Test
    public void validateAddSubdivisionData2() throws IOException {
        GeographyStagingDetail subdivisionDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .standardName("Subdivision 1")
                .geographyType(GeographyType.Subdivision)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166_2").value("HUI").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Subdivision searchRequest = Subdivision.builder()
                .standardName(subdivisionDetail.getStandardName())
                .identifiers(subdivisionDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<SubdivisionIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId()))
                .thenReturn(Optional.of(subdivisionDetail));

        boolean result  = importValidator.validate(subdivisionDetail);

        assertEquals(result, true);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId());
        verify(subdivisionDao, times(1)).getSubdivisionById(subdivisionDetail.getSubdivisionId());
        verify(subdivisionDao, never()).getSubdivision(searchRequest);
    }

    /**
     * Test to validate Subdivision add data flow for new id
     * expect test case passed with validation passed
     */
    @Test
    public void validateAddSubdivisionData3() throws IOException {
        GeographyStagingDetail subdivisionDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .standardName("Subdivision 1")
                .geographyType(GeographyType.Subdivision)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166_2").value("HUI").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Subdivision searchRequest = Subdivision.builder()
                .standardName(subdivisionDetail.getStandardName())
                .countryReference(subdivisionDetail.getCountryId())
                .identifiers(subdivisionDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<SubdivisionIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId()))
                .thenReturn(Optional.of(subdivisionDetail));
        when(subdivisionDao.getSubdivisionById(subdivisionDetail.getSubdivisionId())).thenReturn(null);
        when(subdivisionDao.getSubdivision(searchRequest)).thenReturn(new ArrayList<>());

        boolean result  = importValidator.validate(subdivisionDetail);

        assertEquals(result, true);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId());
        verify(subdivisionDao, times(1)).getSubdivisionById(subdivisionDetail.getCountryId());
        verify(subdivisionDao, times(1)).getSubdivision(searchRequest);
    }

    /**
     * Test to validate Subdivision update data flow for exiting standard name
     * expect test case passed with validation failed
     */
    @Test
    public void validateUpdateSubdivisionData1() throws IOException {
        GeographyStagingDetail subdivisionDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .standardName("Subdivision 1")
                .geographyType(GeographyType.Subdivision)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166_2").value("HUI").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.UPDATE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Subdivision searchRequest = Subdivision.builder()
                .standardName(subdivisionDetail.getStandardName())
                .countryReference(subdivisionDetail.getCountryId())
                .identifiers(subdivisionDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<SubdivisionIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId()))
                .thenReturn(Optional.of(subdivisionDetail));
        when(subdivisionDao.getSubdivisionById(subdivisionDetail.getSubdivisionId())).thenReturn(null);
        when(subdivisionDao.getSubdivision(searchRequest)).thenReturn(new ArrayList<>());

        boolean result  = importValidator.validate(subdivisionDetail);

        assertEquals(result, false);
        assertEquals(subdivisionDetail.getImportStatus(), GeographyImportStatus.FAILED);
        assertEquals(subdivisionDetail.getImportStatusReason(), Constants.FAILED_REASON_ENTITY_NOT_FOUND);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId());
        verify(subdivisionDao, times(1)).getSubdivisionById(subdivisionDetail.getSubdivisionId());
        verify(subdivisionDao, times(1)).getSubdivision(searchRequest);
    }

    /**
     * Test to validate Subdivision update data flow for exiting id
     * expect test case passed with validation failed
     */
    @Test
    public void validateUpdateSubdivisionData2() throws IOException {
        GeographyStagingDetail subdivisionDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .standardName("Subdivision 1")
                .geographyType(GeographyType.Subdivision)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166_2").value("HUI").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.UPDATE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Subdivision searchRequest = Subdivision.builder()
                .standardName(subdivisionDetail.getStandardName())
                .countryReference(subdivisionDetail.getCountryId())
                .identifiers(subdivisionDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<SubdivisionIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId()))
                .thenReturn(Optional.of(subdivisionDetail));
        when(subdivisionDao.getSubdivisionById(subdivisionDetail.getSubdivisionId())).thenReturn(null);

        boolean result  = importValidator.validate(subdivisionDetail);

        assertEquals(result, false);
        assertEquals(subdivisionDetail.getImportStatus(), GeographyImportStatus.FAILED);
        assertEquals(subdivisionDetail.getImportStatusReason(), Constants.FAILED_REASON_ENTITY_NOT_FOUND);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId());
        verify(subdivisionDao, times(1)).getSubdivisionById(subdivisionDetail.getSubdivisionId());
        verify(subdivisionDao, times(1)).getSubdivision(searchRequest);
    }

    /**
     * Test to validate Subdivision update data flow for new id
     * expect test case passed with validation failed
     */
    @Test
    public void validateUpdateSubdivisionData3() throws IOException {
        GeographyStagingDetail subdivisionDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .standardName("Subdivision 1")
                .geographyType(GeographyType.Subdivision)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166_2").value("HUI").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.UPDATE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Subdivision searchRequest = Subdivision.builder()
                .standardName(subdivisionDetail.getStandardName())
                .countryReference(subdivisionDetail.getCountryId())
                .identifiers(subdivisionDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<SubdivisionIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        Subdivision subdivision = Subdivision.builder()
                .id(subdivisionDetail.getSubdivisionId())
                .countryReference(subdivisionDetail.getCountryId())
                .standardName(subdivisionDetail.getStandardName())
                .identifiers(Arrays.asList(com.inttra.mercury.geography.model.GeographyIdentifier.<SubdivisionIdentifierType>builder()
                                                   .type(SubdivisionIdentifierType.ISO3166_2).value("HUI").build()))
                .aka(Arrays.asList()).build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId()))
                .thenReturn(Optional.of(subdivisionDetail));
        when(subdivisionDao.getSubdivisionById(subdivisionDetail.getSubdivisionId())).thenReturn(subdivision);

        boolean result  = importValidator.validate(subdivisionDetail);

        assertEquals(result, false);
        assertEquals(subdivisionDetail.getImportStatus(), GeographyImportStatus.FAILED);
        assertEquals(subdivisionDetail.getImportStatusReason(), Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId());
        verify(subdivisionDao, times(1)).getSubdivisionById(subdivisionDetail.getCountryId());
        verify(subdivisionDao, never()).getSubdivision(searchRequest);
    }


    /**
     * Test to validate Subdivision update data flow for new id
     * expect test case passed with validation passed
     */
    @Test
    public void validateUpdateSubdivisionData4() throws IOException {
        GeographyStagingDetail subdivisionDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .standardName("Subdivision 1")
                .geographyType(GeographyType.Subdivision)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166_2").value("HUI").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.UPDATE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Subdivision searchRequest = Subdivision.builder()
                .standardName(subdivisionDetail.getStandardName())
                .countryReference(subdivisionDetail.getCountryId())
                .identifiers(subdivisionDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<SubdivisionIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        Subdivision subdivision = Subdivision.builder()
                .id(subdivisionDetail.getSubdivisionId())
                .countryReference(subdivisionDetail.getCountryId())
                .standardName(subdivisionDetail.getStandardName())
                .identifiers(Arrays.asList(com.inttra.mercury.geography.model.GeographyIdentifier.<SubdivisionIdentifierType>builder()
                                                   .type(SubdivisionIdentifierType.ISO3166_2).value("USA").build()))
                .aka(Arrays.asList()).build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId()))
                .thenReturn(Optional.of(subdivisionDetail));
        when(subdivisionDao.getSubdivisionById(subdivisionDetail.getSubdivisionId())).thenReturn(subdivision);

        boolean result  = importValidator.validate(subdivisionDetail);

        assertEquals(result, true);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId());
        verify(subdivisionDao, times(1)).getSubdivisionById(subdivisionDetail.getCountryId());
        verify(subdivisionDao, never()).getSubdivision(searchRequest);
    }

    /**
     * Test to validate Subdivision delete data flow for exiting standard name
     * expect test case passed with validation failed
     */
    @Test
    public void validateDeleteSubdivisionData1() throws IOException {
        GeographyStagingDetail subdivisionDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .standardName("Subdivision 1")
                .geographyType(GeographyType.Subdivision)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166_2").value("HUI").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.DELETE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Subdivision searchRequest = Subdivision.builder()
                .standardName(subdivisionDetail.getStandardName())
                .countryReference(subdivisionDetail.getCountryId())
                .identifiers(subdivisionDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<SubdivisionIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId()))
                .thenReturn(Optional.of(subdivisionDetail));
        when(subdivisionDao.getSubdivisionById(subdivisionDetail.getSubdivisionId())).thenReturn(null);
        when(subdivisionDao.getSubdivision(searchRequest)).thenReturn(new ArrayList<>());

        boolean result  = importValidator.validate(subdivisionDetail);

        assertEquals(result, false);
        assertEquals(subdivisionDetail.getImportStatus(), GeographyImportStatus.FAILED);
        assertEquals(subdivisionDetail.getImportStatusReason(), Constants.FAILED_REASON_ENTITY_NOT_FOUND);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId());
        verify(subdivisionDao, times(1)).getSubdivisionById(subdivisionDetail.getSubdivisionId());
        verify(subdivisionDao, times(1)).getSubdivision(searchRequest);
    }

    /**
     * Test to validate Subdivision delete data flow for exiting standard name
     * expect test case passed with validation passed
     */
    @Test
    public void validateDeleteSubdivisionData2() throws IOException {
        GeographyStagingDetail subdivisionDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .standardName("Subdivision 1")
                .geographyType(GeographyType.Subdivision)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166_2").value("HUI").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.DELETE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Subdivision searchRequest = Subdivision.builder()
                .standardName(subdivisionDetail.getStandardName())
                .countryReference(subdivisionDetail.getCountryId())
                .identifiers(subdivisionDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<SubdivisionIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        Subdivision subdivision = Subdivision.builder()
                .id(subdivisionDetail.getSubdivisionId())
                .countryReference(subdivisionDetail.getCountryId())
                .standardName(subdivisionDetail.getStandardName())
                .identifiers(Arrays.asList(com.inttra.mercury.geography.model.GeographyIdentifier.<SubdivisionIdentifierType>builder()
                                                   .type(SubdivisionIdentifierType.ISO3166_2).value("HUI").build()))
                .aka(Arrays.asList()).build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getSubdivisionId()))
                .thenReturn(Optional.of(subdivisionDetail));
        when(subdivisionDao.getSubdivisionById(subdivisionDetail.getSubdivisionId())).thenReturn(subdivision);

        boolean result  = importValidator.validate(subdivisionDetail);

        assertEquals(result, true);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId());
        verify(subdivisionDao, times(1)).getSubdivisionById(subdivisionDetail.getCountryId());
        verify(subdivisionDao, never()).getSubdivision(any());
    }

    /**
     * Test to validate Subdivision data flow for Subdivision dao giving exception
     * expect test case passed with validation passed
     */
    @Test
    public void validateSubDivisionData() throws IOException {
        GeographyStagingDetail subdivisionDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .standardName("Subdivision 1")
                .geographyType(GeographyType.Subdivision)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166_2").value("HUI").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId()))
                .thenReturn(Optional.of(subdivisionDetail));
        when(subdivisionDao.getSubdivisionById(subdivisionDetail.getCountryId())).thenThrow(new IOException());

        boolean result  = importValidator.validate(subdivisionDetail);

        assertEquals(result, true);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(subdivisionDetail.getGeographyType(), subdivisionDetail.getStandardName(), subdivisionDetail.getId());
        verify(subdivisionDao, times(1)).getSubdivisionById(subdivisionDetail.getCountryId());
        verify(subdivisionDao, never()).getSubdivision(any());
    }


    /***********************************************************************************************************************/
    /**
     * Test to validate Location add data flow for exiting standard name
     * expect test case passed with validation failed
     */
    @Test
    public void validateAddLocationData1() throws IOException {
        GeographyStagingDetail locationDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .locationId(1)
                .standardName("Location 1")
                .geographyType(GeographyType.Location)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166Alpha3").value("784").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Location searchRequest = Location.builder()
                .standardName(locationDetail.getStandardName())
                .subdivisionReference(locationDetail.getSubdivisionId())
                .countryReference(locationDetail.getCountryId())
                .identifiers(locationDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<LocationIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        Location location = Location.builder()
                .id(locationDetail.getLocationId())
                .subdivisionReference(locationDetail.getSubdivisionId())
                .countryReference(locationDetail.getCountryId())
                .standardName(locationDetail.getStandardName())
                .identifiers(Arrays.asList(com.inttra.mercury.geography.model.GeographyIdentifier.<LocationIdentifierType>builder()
                                                   .type(LocationIdentifierType.ISO3166Alpha3).value("USA").build()))
                .aka(Arrays.asList()).build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId()))
                .thenReturn(Optional.of(locationDetail));
        when(locationDao.getLocationById(locationDetail.getLocationId())).thenReturn(null);
        when(locationDao.getLocation(searchRequest)).thenReturn(Arrays.asList(new Location[]{location}));

        boolean result  = importValidator.validate(locationDetail);

        assertEquals(result, false);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId());
        verify(locationDao, times(1)).getLocationById(locationDetail.getCountryId());
        verify(locationDao, times(1)).getLocation(searchRequest);
    }

    /**
     * Test to validate country add data flow for exiting id
     * expect test case passed with validation failed
     */
    @Test
    public void validateAddLocationData2() throws IOException {
        GeographyStagingDetail locationDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .locationId(1)
                .standardName("Location 1")
                .geographyType(GeographyType.Location)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166Alpha3").value("784").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Location searchRequest = Location.builder()
                .standardName(locationDetail.getStandardName())
                .identifiers(locationDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<LocationIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        Location location = Location.builder()
                .id(locationDetail.getLocationId())
                .subdivisionReference(locationDetail.getSubdivisionId())
                .countryReference(locationDetail.getCountryId())
                .standardName(locationDetail.getStandardName())
                .identifiers(Arrays.asList(com.inttra.mercury.geography.model.GeographyIdentifier.<LocationIdentifierType>builder()
                                                   .type(LocationIdentifierType.ISO3166Alpha3).value("USA").build()))
                .aka(Arrays.asList()).build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId()))
                .thenReturn(Optional.of(locationDetail));
        when(locationDao.getLocationById(locationDetail.getLocationId())).thenReturn(location);

        boolean result  = importValidator.validate(locationDetail);

        assertEquals(result, false);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId());
        verify(locationDao, times(1)).getLocationById(locationDetail.getLocationId());
        verify(locationDao, never()).getLocation(searchRequest);
    }

    /**
     * Test to validate country add data flow for new id
     * expect test case passed with validation passed
     */
    @Test
    public void validateAddLocationData3() throws IOException {
        GeographyStagingDetail locationDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .locationId(1)
                .standardName("Location 1")
                .geographyType(GeographyType.Location)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166Alpha3").value("784").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Location searchRequest = Location.builder()
                .standardName(locationDetail.getStandardName())
                .countryReference(locationDetail.getCountryId())
                .subdivisionReference(locationDetail.getSubdivisionId())
                .identifiers(locationDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<LocationIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId()))
                .thenReturn(Optional.of(locationDetail));
        when(locationDao.getLocationById(locationDetail.getLocationId())).thenReturn(null);
        when(locationDao.getLocation(searchRequest)).thenReturn(new ArrayList<>());

        boolean result  = importValidator.validate(locationDetail);

        assertEquals(result, true);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId());
        verify(locationDao, times(1)).getLocationById(locationDetail.getCountryId());
        verify(locationDao, times(1)).getLocation(searchRequest);
    }


    /**
     * Test to validate Location update data flow for exiting standard name
     * expect test case passed with validation failed
     */
    @Test
    public void validateUpdateLocationData1() throws IOException {
        GeographyStagingDetail locationDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .locationId(1)
                .standardName("Location 1")
                .geographyType(GeographyType.Location)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166Alpha3").value("784").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.UPDATE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Location searchRequest = Location.builder()
                .standardName(locationDetail.getStandardName())
                .countryReference(locationDetail.getCountryId())
                .subdivisionReference(locationDetail.getSubdivisionId())
                .identifiers(locationDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<LocationIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId()))
                .thenReturn(Optional.of(locationDetail));
        when(locationDao.getLocationById(locationDetail.getLocationId())).thenReturn(null);
        when(locationDao.getLocation(searchRequest)).thenReturn(new ArrayList<>());

        boolean result  = importValidator.validate(locationDetail);

        assertEquals(result, false);
        assertEquals(locationDetail.getImportStatus(), GeographyImportStatus.FAILED);
        assertEquals(locationDetail.getImportStatusReason(), Constants.FAILED_REASON_ENTITY_NOT_FOUND);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId());
        verify(locationDao, times(1)).getLocationById(locationDetail.getCountryId());
        verify(locationDao, times(1)).getLocation(searchRequest);

    }

    /**
     * Test to validate Location update data flow for exiting id
     * expect test case passed with validation failed
     */
    @Test
    public void validateUpdateLocationData2() throws IOException {
        GeographyStagingDetail locationDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .locationId(1)
                .standardName("Location 1")
                .geographyType(GeographyType.Location)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166Alpha3").value("784").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.UPDATE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Location searchRequest = Location.builder()
                .standardName(locationDetail.getStandardName())
                .countryReference(locationDetail.getCountryId())
                .subdivisionReference(locationDetail.getSubdivisionId())
                .identifiers(locationDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<LocationIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        Location location = Location.builder()
                .id(locationDetail.getLocationId())
                .subdivisionReference(locationDetail.getSubdivisionId())
                .countryReference(locationDetail.getCountryId())
                .standardName(locationDetail.getStandardName())
                .identifiers(Arrays.asList(com.inttra.mercury.geography.model.GeographyIdentifier.<LocationIdentifierType>builder()
                                                   .type(LocationIdentifierType.ISO3166Alpha3).value("784").build()))
                .aka(Arrays.asList()).build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId()))
                .thenReturn(Optional.of(locationDetail));
        when(locationDao.getLocationById(locationDetail.getLocationId())).thenReturn(null);

        boolean result  = importValidator.validate(locationDetail);

        assertEquals(result, false);
        assertEquals(locationDetail.getImportStatus(), GeographyImportStatus.FAILED);
        assertEquals(locationDetail.getImportStatusReason(), Constants.FAILED_REASON_ENTITY_NOT_FOUND);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId());
        verify(locationDao, times(1)).getLocationById(locationDetail.getCountryId());
        verify(locationDao, times(1)).getLocation(searchRequest);
    }

    /**
     * Test to validate Location update data flow for new id
     * expect test case passed with validation failed
     */
    @Test
    public void validateUpdateLocationData3() throws IOException {
        GeographyStagingDetail locationDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .locationId(1)
                .standardName("Location 1")
                .geographyType(GeographyType.Location)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166Alpha3").value("784").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.UPDATE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Location searchRequest = Location.builder()
                .standardName(locationDetail.getStandardName())
                .countryReference(locationDetail.getCountryId())
                .subdivisionReference(locationDetail.getSubdivisionId())
                .identifiers(locationDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<LocationIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        Location location = Location.builder()
                .id(locationDetail.getLocationId())
                .subdivisionReference(locationDetail.getSubdivisionId())
                .countryReference(locationDetail.getCountryId())
                .standardName(locationDetail.getStandardName())
                .identifiers(Arrays.asList(com.inttra.mercury.geography.model.GeographyIdentifier.<LocationIdentifierType>builder()
                                                   .type(LocationIdentifierType.ISO3166Alpha3).value("784").build()))
                .aka(Arrays.asList()).build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId()))
                .thenReturn(Optional.of(locationDetail));
        when(locationDao.getLocationById(locationDetail.getLocationId())).thenReturn(location);

        boolean result  = importValidator.validate(locationDetail);

        assertEquals(result, false);
        assertEquals(locationDetail.getImportStatus(), GeographyImportStatus.FAILED);
        assertEquals(locationDetail.getImportStatusReason(), Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId());
        verify(locationDao, times(1)).getLocationById(locationDetail.getCountryId());
        verify(locationDao, never()).getLocation(searchRequest);
    }


    /**
     * Test to validate Location update data flow for new id
     * expect test case passed with validation passed
     */
    @Test
    public void validateUpdateLocationData4() throws IOException {
        GeographyStagingDetail locationDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .locationId(1)
                .standardName("Location 1")
                .geographyType(GeographyType.Location)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166Alpha3").value("784").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.UPDATE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Location searchRequest = Location.builder()
                .standardName(locationDetail.getStandardName())
                .countryReference(locationDetail.getCountryId())
                .subdivisionReference(locationDetail.getSubdivisionId())
                .identifiers(locationDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<LocationIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        Location location = Location.builder()
                .id(locationDetail.getLocationId())
                .subdivisionReference(locationDetail.getSubdivisionId())
                .countryReference(locationDetail.getCountryId())
                .standardName(locationDetail.getStandardName())
                .identifiers(Arrays.asList(com.inttra.mercury.geography.model.GeographyIdentifier.<LocationIdentifierType>builder()
                                                   .type(LocationIdentifierType.ISO3166Alpha3).value("USA").build()))
                .aka(Arrays.asList()).build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId()))
                .thenReturn(Optional.of(locationDetail));
        when(locationDao.getLocationById(locationDetail.getLocationId())).thenReturn(location);

        boolean result  = importValidator.validate(locationDetail);

        assertEquals(result, true);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId());
        verify(locationDao, times(1)).getLocationById(locationDetail.getCountryId());
        verify(locationDao, never()).getLocation(searchRequest);
    }

    /**
     * Test to validate Location delete data flow for exiting standard name
     * expect test case passed with validation failed
     */
    @Test
    public void validateDeleteLocationData1() throws IOException {
        GeographyStagingDetail locationDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .locationId(1)
                .standardName("Location 1")
                .geographyType(GeographyType.Location)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166Alpha3").value("784").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.DELETE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Location searchRequest = Location.builder()
                .standardName(locationDetail.getStandardName())
                .countryReference(locationDetail.getCountryId())
                .subdivisionReference(locationDetail.getSubdivisionId())
                .identifiers(locationDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<LocationIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        Location location = Location.builder()
                .id(locationDetail.getLocationId())
                .subdivisionReference(locationDetail.getSubdivisionId())
                .countryReference(locationDetail.getCountryId())
                .standardName(locationDetail.getStandardName())
                .identifiers(Arrays.asList(com.inttra.mercury.geography.model.GeographyIdentifier.<LocationIdentifierType>builder()
                                                   .type(LocationIdentifierType.ISO3166Alpha3).value("784").build()))
                .aka(Arrays.asList()).build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId()))
                .thenReturn(Optional.of(locationDetail));
        when(locationDao.getLocationById(locationDetail.getLocationId())).thenReturn(null);
        when(locationDao.getLocation(searchRequest)).thenReturn(new ArrayList<>());

        boolean result  = importValidator.validate(locationDetail);

        assertEquals(result, false);
        assertEquals(locationDetail.getImportStatus(), GeographyImportStatus.FAILED);
        assertEquals(locationDetail.getImportStatusReason(), Constants.FAILED_REASON_ENTITY_NOT_FOUND);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId());
        verify(locationDao, times(1)).getLocationById(locationDetail.getCountryId());
        verify(locationDao, times(1)).getLocation(searchRequest);
    }

    /**
     * Test to validate Location delete data flow for exiting standard name
     * expect test case passed with validation passed
     */
    @Test
    public void validateDeleteLocationData2() throws IOException {
        GeographyStagingDetail locationDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .locationId(1)
                .standardName("Location 1")
                .geographyType(GeographyType.Location)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166Alpha3").value("784").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.DELETE)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        Location searchRequest = Location.builder()
                .standardName(locationDetail.getStandardName())
                .countryReference(locationDetail.getCountryId())
                .subdivisionReference(locationDetail.getSubdivisionId())
                .identifiers(locationDetail.getGeographyIdentifier().stream()
                                     .map(identifier ->
                                                  (com.inttra.mercury.geography.model.GeographyIdentifier<LocationIdentifierType>) identifier)
                                     .collect(Collectors.toList()))
                .build();

        Location location = Location.builder()
                .id(locationDetail.getLocationId())
                .subdivisionReference(locationDetail.getSubdivisionId())
                .countryReference(locationDetail.getCountryId())
                .standardName(locationDetail.getStandardName())
                .identifiers(Arrays.asList(com.inttra.mercury.geography.model.GeographyIdentifier.<LocationIdentifierType>builder()
                                                   .type(LocationIdentifierType.ISO3166Alpha3).value("784").build()))
                .aka(Arrays.asList()).build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId()))
                .thenReturn(Optional.of(locationDetail));
        when(locationDao.getLocationById(locationDetail.getLocationId())).thenReturn(location);

        boolean result  = importValidator.validate(locationDetail);

        assertEquals(result, true);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId());
        verify(locationDao, times(1)).getLocationById(locationDetail.getCountryId());
        verify(locationDao, never()).getLocation(searchRequest);
    }

    /**
     * Test to validate Location data flow for location dao giving exception
     * expect test case passed with validation passed
     */
    @Test
    public void validateLocationData() throws IOException {
        GeographyStagingDetail locationDetail = GeographyStagingDetail.builder()
                .id(1)
                .countryId(1)
                .subdivisionId(1)
                .locationId(1)
                .standardName("Location 1")
                .geographyType(GeographyType.Location)
                .identifiers(Arrays.asList(GeographyIdentifier.builder().type("ISO3166Alpha3").value("784").build()))
                .alternateNames(Arrays.asList())
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.PENDING_APPROVAL)
                .build();

        when(geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId()))
                .thenReturn(Optional.of(locationDetail));
        when(locationDao.getLocationById(locationDetail.getLocationId())).thenThrow(new IOException());

        boolean result  = importValidator.validate(locationDetail);

        assertEquals(result, true);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetailByNameId(locationDetail.getGeographyType(), locationDetail.getStandardName(), locationDetail.getId());
        verify(locationDao, times(1)).getLocationById(locationDetail.getCountryId());
        verify(locationDao, never()).getLocation(any());
    }
}
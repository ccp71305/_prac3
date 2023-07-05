package com.inttra.mercury.manage.geography.services;

import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.persistence.CountryDao;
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
    private CountryDao countryDao;

    @Mock
    private  GeographyStagingDetailDao geographyStagingDetailDao;

    private CountryValidator countryValidator;

    @Mock
    private SubdivisionValidator subdivisionValidator;

    @Mock
    private LocationValidator locationValidator;

    private ImportValidator importValidator;

    @Before
    public void setUp() {
        countryValidator = new CountryValidator(countryDao, geographyStagingDetailDao);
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

        when(geographyStagingDetailDao.getLatestGeographyStagingDetail(countryDetail.getGeographyType(), countryDetail.getStandardName()))
                .thenReturn(Optional.of(countryDetail));
        when(countryDao.getCountryById(countryDetail.getCountryId())).thenReturn(null);
        when(countryDao.getCountry(searchRequest)).thenReturn(Arrays.asList(new Country[]{country}));

        boolean result  = importValidator.validate(countryDetail);

        assertEquals(result, false);
        verify(geographyStagingDetailDao, times(1)).getLatestGeographyStagingDetail(countryDetail.getGeographyType(), countryDetail.getStandardName());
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

        when(geographyStagingDetailDao.getLatestGeographyStagingDetail(countryDetail.getGeographyType(), countryDetail.getStandardName()))
                .thenReturn(Optional.of(countryDetail));
        when(countryDao.getCountryById(countryDetail.getCountryId())).thenReturn(country);

        boolean result  = importValidator.validate(countryDetail);

        assertEquals(result, false);
        verify(geographyStagingDetailDao, times(1)).getLatestGeographyStagingDetail(countryDetail.getGeographyType(), countryDetail.getStandardName());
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

        when(geographyStagingDetailDao.getLatestGeographyStagingDetail(countryDetail.getGeographyType(), countryDetail.getStandardName()))
                .thenReturn(Optional.of(countryDetail));
        when(countryDao.getCountryById(countryDetail.getCountryId())).thenReturn(null);
        when(countryDao.getCountry(searchRequest)).thenReturn(new ArrayList<>());

        boolean result  = importValidator.validate(countryDetail);

        assertEquals(result, true);
        verify(geographyStagingDetailDao, times(1))
                .getLatestGeographyStagingDetail(countryDetail.getGeographyType(), countryDetail.getStandardName());
        verify(countryDao, times(1)).getCountryById(countryDetail.getCountryId());
        verify(countryDao, times(1)).getCountry(searchRequest);
    }
}
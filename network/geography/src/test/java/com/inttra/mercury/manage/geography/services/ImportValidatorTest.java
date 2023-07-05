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
import java.util.Arrays;
import java.util.stream.Collectors;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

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

    @Test
    public void validateCountry() throws IOException {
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

        importValidator.validate(countryDetail);

        verify(geographyStagingDetailDao, times(1)).getLatestGeographyStagingDetail(countryDetail.getGeographyType(), countryDetail.getStandardName());
        verify(countryDao, times(1)).getCountryById(countryDetail.getCountryId());
        verify(countryDao, times(1)).getCountry(searchRequest);
    }
}
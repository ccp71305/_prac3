package com.inttra.mercury.geography.services;

import com.inttra.mercury.geography.model.CurrencyCode;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class GeographyServiceTest {

    private GeographyService geographyService;
    private GeographyDao geographyDao;
    private SubdivisionDao subdivisionDao;
    private CountryDao countryDao;

    @Before
    public void setUp() throws Exception {
        geographyDao = mock(GeographyDao.class);
        subdivisionDao = mock(SubdivisionDao.class);
        countryDao = mock(CountryDao.class);
        geographyService = new GeographyService(geographyDao, subdivisionDao, countryDao);

        CurrencyCode cc01 = CurrencyCode.builder()
                .id(1)
                .countryId(2075)
                .provider("PROVIDER1")
                .name("United States Dollar")
                .alphaCode("USD")
                .build();
        CurrencyCode cc02 = CurrencyCode.builder()
                .id(2)
                .countryId(2075)
                .provider("INTTRA")
                .name("United States Dollar")
                .alphaCode("USD")
                .build();
        when(countryDao.getCurrencyCodesForCountry(eq(2075))).thenReturn(Arrays.asList(cc01, cc02));
    }

    @Test
    public void getCurrencyCodeForCountryWithDefaultProvider() {
        Optional<CurrencyCode> currencyCode = geographyService.getCurrencyCodeForCountry(2075);
        assertTrue(currencyCode.isPresent());
        assertEquals("INTTRA", currencyCode.get().getProvider());
        assertEquals("USD", currencyCode.get().getAlphaCode());
        verify(countryDao, times(1)).getCurrencyCodesForCountry(eq(2075));
        verifyNoMoreInteractions(countryDao, geographyDao, subdivisionDao);
    }

    @Test
    public void getCurrentCodeForCountryForProvider() {
        Optional<CurrencyCode> currencyCode = geographyService.getCurrencyCodeForCountry(2075, "PROVIDER1");
        assertTrue(currencyCode.isPresent());
        assertEquals("PROVIDER1", currencyCode.get().getProvider());
        assertEquals("USD", currencyCode.get().getAlphaCode());
        verify(countryDao, times(1)).getCurrencyCodesForCountry(eq(2075));
        verifyNoMoreInteractions(countryDao, geographyDao, subdivisionDao);
    }

    @Test
    public void getCurrentCodeForCountryForMissingProvider() {
        Optional<CurrencyCode> currencyCode = geographyService.getCurrencyCodeForCountry(2075, "PROVIDER2");
        assertTrue(currencyCode.isPresent());
        assertEquals("INTTRA", currencyCode.get().getProvider());
        assertEquals("USD", currencyCode.get().getAlphaCode());
        verify(countryDao, times(1)).getCurrencyCodesForCountry(eq(2075));
        verifyNoMoreInteractions(countryDao, geographyDao, subdivisionDao);
    }
}
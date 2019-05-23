package com.inttra.mercury.geography.services;

import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.model.Aka;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class CountrySearchServiceTest {
    private CountryDao countryDao;
    private CountrySearchService countrySearchService;

    private List<Country> fakeCountries;

    @Before
    public void setUp() throws IOException {
        countryDao = mock(CountryDao.class);

        fakeCountries = Arrays.asList(
                Country.builder().id(1).standardName("RUSSIAN FEDERATION").aka(Arrays.asList(Aka.builder().id(1).value("USSR").build())).build(),
                Country.builder().id(2).standardName("SINGAPORE").build(),
                Country.builder().id(3).standardName("UNITED STATES MINOR OUTLYING ISLANDS").build(),
                Country.builder().id(4).standardName("UNITED STATES").identifiers(Arrays.asList(GeographyIdentifier.<CountryIdentifierType>builder().value("USA").build())).build()
        );

        given(countryDao.getAllCountry()).willReturn(fakeCountries);

        countrySearchService = new CountrySearchService(countryDao);
    }

    @Test
    public void search() {
        // returns everything on empty input
        assertEquals(fakeCountries, countrySearchService.search(""));

        // returns nothing when search criteria doesn't match any results
        assertEquals(Collections.emptyList(), countrySearchService.search("ZZZ"));

        // handles single result based on full "standardName"
        assertEquals(Arrays.asList(fakeCountries.get(1)), countrySearchService.search("SINGAPORE"));

        // handles multiple results based on partial "standardName"
        assertEquals(Arrays.asList(fakeCountries.get(2), fakeCountries.get(3)), countrySearchService.search("united"));

        // handles search using partial "aka"
        assertEquals(Arrays.asList(fakeCountries.get(0)), countrySearchService.search("uss"));

        // handles search using "identifier"
        assertEquals(Arrays.asList(fakeCountries.get(3)), countrySearchService.search("usa"));
    }
}

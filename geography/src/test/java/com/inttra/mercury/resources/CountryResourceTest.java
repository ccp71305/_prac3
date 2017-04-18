package com.inttra.mercury.resources;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.AppInjectorTest;
import com.inttra.mercury.base.IntegrationTest;

import com.inttra.mercury.country.resources.CountryResource;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.country.model.Country;
import com.inttra.mercury.country.model.CountryIdentifierType;
import com.inttra.mercury.country.persistence.CountryDao;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test Class for Country Resource
 * Created by rnd001 on 2/23/2017.
 */
@Category(IntegrationTest.class)
public class CountryResourceTest {

    private static final CountryDao mockCountryDao = mock(CountryDao.class);

    private static CountryResource instance = null;
    private static final String SAMPLE_UUID_STRING = "2640e74a-9217-40d5-a5c3-114e70b86aef";
    private static final String identifier_id = UUID.randomUUID().toString();
    private static final String aka_id = UUID.randomUUID().toString();

    private static Country expectedCountryResult = null;
    private static List<Country> expectedCountryResultList = null;


    @BeforeClass
    public static void before() throws IOException {
        //NOTE: Using generic Test AppInjector for Guice Configurations
        // If different injector config needed for tests - create different injector here...
        final Injector injector = Guice.createInjector(new AppInjectorTest());
//        instance = injector.getInstance(ICountryResource.class);
        instance = new CountryResource(mockCountryDao);

        Identifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new Identifier<CountryIdentifierType>();
//        countryIdentifierTypeIdentifier.setId(identifier_id);
        countryIdentifierTypeIdentifier.setValue("US");
        countryIdentifierTypeIdentifier.setType(CountryIdentifierType.ISOAlpha2);
        Aka aka = new Aka();
        aka.setValue("USA");
        aka.setActive(true);

        List<Identifier<CountryIdentifierType>> identifierList = new ArrayList<Identifier<CountryIdentifierType>>();
        identifierList.add(countryIdentifierTypeIdentifier);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        expectedCountryResult = Country.builder()
              .standardName("Country")
              .status("Active")
              .id(1)
              .identifiers(identifierList)
              .aka(akaList).build();

        expectedCountryResultList = new ArrayList<Country>();
        expectedCountryResultList.add(expectedCountryResult);
        expectedCountryResultList.add(expectedCountryResult);

        when(mockCountryDao.getCountryById(eq(1)))
              .thenReturn(expectedCountryResult);
        when(mockCountryDao.getCountry(Country.builder().standardName("Country").status("Active").identifiers(new ArrayList<Identifier<CountryIdentifierType>>()).aka(new ArrayList<Aka>()).build()))
              .thenReturn(expectedCountryResultList);
        when(mockCountryDao.getAllCountry())
              .thenReturn(expectedCountryResultList);
        when(mockCountryDao.addNewCountry(eq(expectedCountryResult)))
              .thenReturn(expectedCountryResult);

    }

    @Test
    public void addNewCountry() throws Exception {
        Country country = instance.addNewCountry(expectedCountryResult);

        assertEquals(country.getStandardName(), "Country");
    }

    @Test
    public void getCountryById() throws Exception {
        Country country = instance.getCountryById(1);
        assertEquals(country.getStandardName(), "Country");
    }

    @Test
    public void getCountry() throws Exception {
        List<Country> country = instance.getCountry("Country", null, null, "Active", null, null, null, null);
        assertEquals(country.get(0).getStandardName(), "Country");
    }

    @Test
    public void getAllCountries() throws Exception {
        List<Country> countries = instance.getCountry(null, null, null, null, null, null, null, null);
        assertTrue(countries.size() == 2);
    }

}
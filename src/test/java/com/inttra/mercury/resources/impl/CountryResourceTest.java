package com.inttra.mercury.resources.impl;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.AppInjectorTest;
import com.inttra.mercury.base.IntegrationTest;

import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.country.CountryIdentifierType;
import com.inttra.mercury.persistence.ICountryDao;
import com.inttra.mercury.persistence.impl.CountryDaoImpl;
import com.inttra.mercury.resources.ICountryResource;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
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

    private static final ICountryDao mockCountryDao = mock(CountryDaoImpl.class);

    private static ICountryResource instance = null;
    private static final String SAMPLE_UUID_STRING = "2640e74a-9217-40d5-a5c3-114e70b86aef";
    private static final String identifier_id = UUID.randomUUID().toString();
    private static final String aka_id = UUID.randomUUID().toString();

    private static Country expectedCountryResult = null;
    private static List<Country> expectedCountryResultArray = null;


    @BeforeClass
    public static void before() {
        //NOTE: Using generic Test AppInjector for Guice Configurations
        // If different injector config needed for tests - create different injector here...
        final Injector injector = Guice.createInjector(new AppInjectorTest());
//        instance = injector.getInstance(ICountryResource.class);
        instance = new CountryResource(mockCountryDao);

        Identifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new Identifier<CountryIdentifierType>()
              .setId(identifier_id).setValue("US").setType(CountryIdentifierType.ISOAlpha2);
        Aka aka = new Aka().setValue("USA").setActive(true).setId(aka_id);

        List<Identifier<CountryIdentifierType>> identifierList = new ArrayList<Identifier<CountryIdentifierType>>();
        identifierList.add(countryIdentifierTypeIdentifier);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        expectedCountryResult = new Country()
              .setStandardName("Country")
              .setStatus("active")
              .setId(SAMPLE_UUID_STRING)
              .setIdentifiers(identifierList)
              .setAka(akaList);

        expectedCountryResultArray = new ArrayList<Country>();
        expectedCountryResultArray.add(expectedCountryResult);
        expectedCountryResultArray.add(expectedCountryResult);

        try {
            when(mockCountryDao.getCountryById(eq(SAMPLE_UUID_STRING)))
                  .thenReturn(expectedCountryResult);
            when(mockCountryDao.getCountry(eq(expectedCountryResult.getStandardName())))
                  .thenReturn(expectedCountryResult);
            when(mockCountryDao.addNewCountry(eq(expectedCountryResult)))
                  .thenReturn(expectedCountryResult);
            when(mockCountryDao.getAllCountries())
                  .thenReturn(expectedCountryResultArray);
        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void addNewCountry() throws Exception {
        Country country = instance.addNewCountry(expectedCountryResult);

        assertEquals(country.getStandardName(), "Country");
    }

    @Test
    public void getCountryById() throws Exception {
        Country country = instance.getCountryById(SAMPLE_UUID_STRING);
        assertEquals(country.getStandardName(), "Country");
    }

    @Test
    public void getCountry() throws Exception {
        Country country = instance.getCountry("Country").get(0);
        assertEquals(country.getStandardName(), "Country");
    }

    @Test
    public void getAllCountries() throws Exception {
        List<Country> countries = instance.getCountry("");
        assertTrue(countries.size() == 2);
    }

}
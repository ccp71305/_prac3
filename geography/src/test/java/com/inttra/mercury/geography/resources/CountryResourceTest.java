package com.inttra.mercury.geography.resources;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;

import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.resources.CountryResource;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.persistence.CountryDao;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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

    private static Country expectedCountryResult = null;
    private static List<Country> expectedCountryResultList = null;


    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
          Collections.singleton(CountryMapper.class),
          Collections.emptyList()
    );

    @BeforeClass
    public static void before() throws IOException {
        instance = databaseRule.getInstance(CountryResource.class);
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
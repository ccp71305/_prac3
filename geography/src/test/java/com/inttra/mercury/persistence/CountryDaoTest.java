package com.inttra.mercury.persistence;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.AppInjectorTest;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;

import com.inttra.mercury.country.persistence.CountryDao;
import com.inttra.mercury.country.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.country.model.Country;
import com.inttra.mercury.country.model.CountryIdentifierType;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * CountryDaoTest - Test for Country Resource Persistence via ICountryDao
 */
@Category(IntegrationTest.class)
public class CountryDaoTest {

    private static CountryDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
          Collections.singleton(CountryMapper.class),
          Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(CountryDao.class);
    }

    /**
     * Unit test method to add a new Country
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void addNewCountry() throws IOException, ParseException {
        Identifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new Identifier<CountryIdentifierType>();
        countryIdentifierTypeIdentifier.setValue("US");
        countryIdentifierTypeIdentifier.setType(CountryIdentifierType.ISOAlpha2);

        List<Identifier<CountryIdentifierType>> identifierList = new ArrayList<Identifier<CountryIdentifierType>>();
        identifierList.add(countryIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setValue("USA");
        aka.setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        Country countryNew = persistenceLayer.addNewCountry(Country.builder()
                .standardName("Country")
                .status("active")
                .identifiers(identifierList)
                .aka(akaList).build()
        );

        Country country = (Country) persistenceLayer.getCountryById(countryNew.getId());
        assertEquals(country.getStandardName(), "Country");
        assertEquals(country.getIdentifiers().get(0).getValue(), "US");
        assertEquals(country.getAka().get(0).getValue(), "USA");
    }

    /**
     * Unit test method for getting country by id
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getCountryById() throws IOException, ParseException {
        Identifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new Identifier<CountryIdentifierType>();
        countryIdentifierTypeIdentifier.setValue("US");
        countryIdentifierTypeIdentifier.setType(CountryIdentifierType.ISOAlpha2);

        List<Identifier<CountryIdentifierType>> identifierList = new ArrayList<Identifier<CountryIdentifierType>>();
        identifierList.add(countryIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setValue("USA");
        aka.setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        persistenceLayer.addNewCountry(Country.builder().id(1)
              .standardName("Country")
              .status("active")
              .identifiers(identifierList)
              .aka(akaList).build()
        );

        Country country = (Country) persistenceLayer.getCountryById(1);
        assertEquals(country.getStandardName(), "Country");
        assertTrue(country.getIdentifiers().size() == 1);
        assertTrue(country.getAka().size() == 1);
        assertEquals(country.getIdentifiers().get(0).getValue(), "US");
        assertEquals(country.getAka().get(0).getValue(), "USA");
    }

    /**
     * Unit test method for getting a country by Standard Name
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getCountry() throws IOException, ParseException {
        Country country = Country.builder().standardName("Country").build();
        persistenceLayer.addNewCountry(country);

        List<Country> countries = persistenceLayer.getCountry(country);
        assertEquals(countries.get(0).getStandardName(), "Country");
    }

    @Test
    public void getAllCountries() throws Exception {
        List<Country> preTestCountries = persistenceLayer.getAllCountry();
        Identifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new Identifier<CountryIdentifierType>();
        countryIdentifierTypeIdentifier.setValue("US");
        countryIdentifierTypeIdentifier.setType(CountryIdentifierType.ISOAlpha2);

        List<Identifier<CountryIdentifierType>> identifierList = new ArrayList<Identifier<CountryIdentifierType>>();
        identifierList.add(countryIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setValue("USA");
        aka.setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        persistenceLayer.addNewCountry(Country.builder()
              .standardName("Country 1")
              .status("active")
              .identifiers(identifierList)
              .aka(akaList).build()
        );

        persistenceLayer.addNewCountry(Country.builder()
              .standardName("Country 2")
              .status("active")
              .identifiers(identifierList)
              .aka(akaList).build()
        );

        List<Country> countries = persistenceLayer.getAllCountry();
        System.out.println(countries.size());
        assertTrue(countries.size() > preTestCountries.size());
        assertTrue(preTestCountries.size() + 2 == countries.size());
    }

    @Test
    public void upsertCountry() throws Exception {
        Identifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new Identifier<CountryIdentifierType>();
        countryIdentifierTypeIdentifier.setValue("US");
        countryIdentifierTypeIdentifier.setType(CountryIdentifierType.ISOAlpha2);

        List<Identifier<CountryIdentifierType>> identifierList = new ArrayList<Identifier<CountryIdentifierType>>();
        identifierList.add(countryIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setValue("USA");
        aka.setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        Country countryNew = persistenceLayer.addNewCountry(Country.builder()
              .standardName("Country")
              .status("active")
              .identifiers(identifierList)
              .aka(akaList).build()
        );

        countryNew.setStandardName("CountryUpdate");
        Country countryUpdated = persistenceLayer.upsertCountry(countryNew);
        assertEquals(countryUpdated.getStandardName(), countryNew.getStandardName());
    }

    @Test
    public void deleteCountry() throws Exception {
        Identifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new Identifier<CountryIdentifierType>();
        countryIdentifierTypeIdentifier.setValue("US");
        countryIdentifierTypeIdentifier.setType(CountryIdentifierType.ISOAlpha2);

        List<Identifier<CountryIdentifierType>> identifierList = new ArrayList<Identifier<CountryIdentifierType>>();
        identifierList.add(countryIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setValue("USA");
        aka.setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        Country countryNew = persistenceLayer.addNewCountry(Country.builder()
              .standardName("Country")
              .status("active")
              .identifiers(identifierList)
              .aka(akaList).build()
        );

        assertEquals(1, persistenceLayer.deleteCountry(countryNew.getId()));
    }

}

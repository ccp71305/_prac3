package com.inttra.mercury.persistence;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.AppInjectorTest;
import com.inttra.mercury.base.IntegrationTest;

import com.inttra.mercury.country.persistence.CountryDao;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.country.model.Country;
import com.inttra.mercury.country.model.CountryIdentifierType;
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

/**
 * CountryDaoTest - Test for Country Resource Persistence via ICountryDao
 */
@Category(IntegrationTest.class)
public class CountryDaoTest {

    private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
    private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);
    private static CountryDao persistenceLayer;

    @BeforeClass
    public static void before() {
        //NOTE: Using generic Test AppInjector for Guice Configurations
            // If different injector config needed for tests - create different injector here...
        final Injector injector = Guice.createInjector(new AppInjectorTest());
        persistenceLayer = injector.getInstance(CountryDao.class);
    }

    /**
     * Unit test method to add a new Country
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void addNewCountry() throws IOException, ParseException {
        String id = UUID.randomUUID().toString();
        String identifier_id = UUID.randomUUID().toString();
        String aka_id = UUID.randomUUID().toString();

        Identifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new Identifier<CountryIdentifierType>();
        countryIdentifierTypeIdentifier.setId(identifier_id);
        countryIdentifierTypeIdentifier.setValue("US");
        countryIdentifierTypeIdentifier.setType(CountryIdentifierType.ISOAlpha2);

        List<Identifier<CountryIdentifierType>> identifierList = new ArrayList<Identifier<CountryIdentifierType>>();
        identifierList.add(countryIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setId(aka_id).setValue("USA").setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        persistenceLayer.addNewCountry(new Country().setId(id)
                .setStandardName("Country")
                .setStatus("active")
                .setIdentifiers(identifierList)
                .setAka(akaList)
        );

        Country country = (Country) persistenceLayer.getCountryById(id);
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
        String id = UUID.randomUUID().toString();
        String identifier_id = UUID.randomUUID().toString();
        String aka_id = UUID.randomUUID().toString();

        Identifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new Identifier<CountryIdentifierType>();
        countryIdentifierTypeIdentifier.setId(identifier_id);
        countryIdentifierTypeIdentifier.setValue("US");
        countryIdentifierTypeIdentifier.setType(CountryIdentifierType.ISOAlpha2);

        List<Identifier<CountryIdentifierType>> identifierList = new ArrayList<Identifier<CountryIdentifierType>>();
        identifierList.add(countryIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setId(aka_id).setValue("USA").setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        persistenceLayer.addNewCountry(new Country().setId(id)
              .setStandardName("Country")
              .setStatus("active")
              .setIdentifiers(identifierList)
              .setAka(akaList)
        );

        Country country = (Country) persistenceLayer.getCountryById(id);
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
        String id = UUID.randomUUID().toString();

        persistenceLayer.addNewCountry(new Country().setId(id).setStandardName("Country"));

        List<Country> country = persistenceLayer.getCountry("Country");
        assertEquals(country.get(0).getStandardName(), "Country");
    }

    @Test
    public void getAllCountries() throws Exception {

        List<Country> preTestCountries = persistenceLayer.getCountry(null);

        String id1 = UUID.randomUUID().toString();
        String id2 = UUID.randomUUID().toString();
        String identifier_id = UUID.randomUUID().toString();
        String aka_id = UUID.randomUUID().toString();

        Identifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new Identifier<CountryIdentifierType>();
        countryIdentifierTypeIdentifier.setId(identifier_id);
        countryIdentifierTypeIdentifier.setValue("US");
        countryIdentifierTypeIdentifier.setType(CountryIdentifierType.ISOAlpha2);

        List<Identifier<CountryIdentifierType>> identifierList = new ArrayList<Identifier<CountryIdentifierType>>();
        identifierList.add(countryIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setId(aka_id).setValue("USA").setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        persistenceLayer.addNewCountry(new Country().setId(id1)
              .setStandardName("Country 1")
              .setStatus("active")
              .setIdentifiers(identifierList)
              .setAka(akaList)
        );

        persistenceLayer.addNewCountry(new Country().setId(id2)
              .setStandardName("Country 2")
              .setStatus("active")
              .setIdentifiers(identifierList)
              .setAka(akaList)
        );

        List<Country> countries = persistenceLayer.getCountry(null);
        System.out.println(countries.size());
        assertTrue(countries.size() > preTestCountries.size());
        assertTrue(preTestCountries.size() + 2 == countries.size());
    }

}

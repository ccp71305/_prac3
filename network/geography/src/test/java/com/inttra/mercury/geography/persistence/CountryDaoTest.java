package com.inttra.mercury.geography.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.CurrencyCode;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Region;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapperReadOnly;
import com.inttra.mercury.model.Aka;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * CountryDaoTest - Test for Country Resource Persistence via ICountryDao
 */
@Category(IntegrationTest.class)
public class CountryDaoTest {

    private static CountryDao persistenceLayer;
    private static List<Integer> countryIds = null;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(CountryMapper.class, CountryMapperReadOnly.class),
            Collections.emptyList(),
            ServiceName.GEOGRAPHY
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(CountryDao.class);
        countryIds = new ArrayList<>();
    }

    @AfterClass
    public static void after() {
        for (Integer countryId : countryIds) {
            persistenceLayer.deleteCountry(countryId);
        }
    }


    /**
     * Unit test method to add a new Country
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void addNewCountry() throws IOException, ParseException {
        GeographyIdentifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new GeographyIdentifier<CountryIdentifierType>();
        countryIdentifierTypeIdentifier.setValue("US");
        countryIdentifierTypeIdentifier.setType(CountryIdentifierType.ISOAlpha2);

        List<GeographyIdentifier<CountryIdentifierType>> identifierList = new ArrayList<>();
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

        countryIds.add(countryNew.getId());

        Country country = (Country) persistenceLayer.getCountryById(countryNew.getId());

        System.out.println(country.getIdentifiers().get(0).getType());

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
        GeographyIdentifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new GeographyIdentifier<CountryIdentifierType>();
        countryIdentifierTypeIdentifier.setValue("US");
        countryIdentifierTypeIdentifier.setType(CountryIdentifierType.ISOAlpha2);

        List<GeographyIdentifier<CountryIdentifierType>> identifierList = new ArrayList<>();
        identifierList.add(countryIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setValue("USA");
        aka.setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        Country country1 = persistenceLayer.addNewCountry(Country.builder()
              .standardName("Country")
              .status("active")
              .identifiers(identifierList)
              .aka(akaList).build()
        );

        countryIds.add(country1.getId());

        Country country = (Country) persistenceLayer.getCountryById(country1.getId());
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

        countryIds.add(country.getId());

        List<Country> countries = persistenceLayer.getCountry(country);
        assertEquals(countries.get(0).getStandardName(), "Country");
    }

    @Test
    public void getAllCountries() throws Exception {
        List<Country> preTestCountries = persistenceLayer.getAllCountry();
        GeographyIdentifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new GeographyIdentifier<CountryIdentifierType>();
        countryIdentifierTypeIdentifier.setValue("US");
        countryIdentifierTypeIdentifier.setType(CountryIdentifierType.ISOAlpha2);

        List<GeographyIdentifier<CountryIdentifierType>> identifierList = new ArrayList<>();
        identifierList.add(countryIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setValue("USA");
        aka.setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        Country country1 = persistenceLayer.addNewCountry(Country.builder()
              .standardName("Country 1")
              .status("active")
              .identifiers(identifierList)
              .aka(akaList).build()
        );

        countryIds.add(country1.getId());

        Country country2 = persistenceLayer.addNewCountry(Country.builder()
              .standardName("Country 2")
              .status("active")
              .identifiers(identifierList)
              .aka(akaList).build()
        );

        countryIds.add(country2.getId());

        List<Country> countries = persistenceLayer.getAllCountry();
        System.out.println(countries.size());
        assertTrue(countries.size() > preTestCountries.size());
        assertTrue(preTestCountries.size() + 2 == countries.size());
    }

    @Test
    public void upsertCountry() throws Exception {
        GeographyIdentifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new GeographyIdentifier<CountryIdentifierType>();
        countryIdentifierTypeIdentifier.setValue("US");
        countryIdentifierTypeIdentifier.setType(CountryIdentifierType.ISOAlpha2);

        List<GeographyIdentifier<CountryIdentifierType>> identifierList = new ArrayList<>();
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

        countryIds.add(countryNew.getId());

        countryNew.setStandardName("CountryUpdate");
        Country countryUpdated = persistenceLayer.upsertCountry(countryNew);
        assertEquals(countryUpdated.getStandardName(), countryNew.getStandardName());
    }

    @Test
    public void deleteCountry() throws Exception {
        GeographyIdentifier<CountryIdentifierType> countryIdentifierTypeIdentifier = new GeographyIdentifier<CountryIdentifierType>();
        countryIdentifierTypeIdentifier.setValue("US");
        countryIdentifierTypeIdentifier.setType(CountryIdentifierType.ISOAlpha2);

        List<GeographyIdentifier<CountryIdentifierType>> identifierList = new ArrayList<>();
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

    @Test
    public void getCurrencyCode() {
        // 2075 --> countryId for United States
        List<CurrencyCode> currencyCodeList = persistenceLayer.getCurrencyCodesForCountry(2075);
        assertFalse(currencyCodeList.isEmpty());
        assertTrue(currencyCodeList.stream().anyMatch(cc -> "USD".equalsIgnoreCase(cc.getAlphaCode())));
    }

    @Test
    public void getRegion() {
        // 2075 --> countryId for United States
        List<Region> regionList = persistenceLayer.getRegions(2075);
        assertFalse(regionList.isEmpty());
        assertTrue(regionList.stream().anyMatch(region -> "US".equalsIgnoreCase(region.getName())));
        assertTrue(regionList.stream().anyMatch(region -> "INTTRA".equalsIgnoreCase(region.getProvider())));

    }
}

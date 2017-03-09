package com.inttra.mercury.persistence;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.connectors.db.aurora.transact.TransactWithSQL;
import com.inttra.mercury.connectors.db.dynamodb.transact.TransactWithDocument;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.aurora.builder.country.CountryMyBatisQueryBuilder;
import com.inttra.mercury.model.aurora.builder.networkparticipant.NetworkParticipantMyBatisQueryBuilder;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.country.CountryIdentifierType;
import com.inttra.mercury.model.dynamodb.builder.country.CountryItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.location.LocationItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.persistence.impl.CountryDaoImpl;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * CountryDaoImplTest - Test for Country Resource Persistence via ICountryDao
 */
public class CountryDaoImplTest {

    private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
    private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);
    private ICountryDao persistenceLayer;

    @Before
    public void beforeEach() {
        final Injector injector = Guice.createInjector(new CountryDaoImplTest.MyModule());
        persistenceLayer = injector.getInstance(ICountryDao.class);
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
        countryIdentifierTypeIdentifier.setId(identifier_id).setValue("US").setType(CountryIdentifierType.IsoCodes2Character);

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
        countryIdentifierTypeIdentifier.setId(identifier_id).setValue("US").setType(CountryIdentifierType.IsoCodes2Character);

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

        persistenceLayer.addNewCountry(new Country().setId(id)
                .setStandardName("Country"));

        Country country = (Country) persistenceLayer.getCountry("Country");
        assertEquals(country.getStandardName(), "Country");
    }


    /**
     * Guice Configuration
     */
    private static class MyModule extends AbstractModule {

        protected void configure() {

            bind(ICountryDao.class).to(CountryDaoImpl.class);

            MapBinder<Class, IMyBatisQueryBuilder> myBatisQueryBuilderMap = MapBinder.newMapBinder(binder(), Class.class, IMyBatisQueryBuilder.class);
            myBatisQueryBuilderMap.addBinding(NetworkParticipant.class).to(NetworkParticipantMyBatisQueryBuilder.class);
            myBatisQueryBuilderMap.addBinding(Country.class).to(CountryMyBatisQueryBuilder.class);

            bind(new TypeLiteral<ITransact<Country>>() {
            }).to(new TypeLiteral<TransactWithSQL<Country>>() {
            });

/*            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);
    //      bind(ITransact.class).to(TransactWithMapper.class);
            bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Country>>() {
            }).to(new TypeLiteral<TransactWithDocument<Country>>() {
            });
            MapBinder<Class, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), Class.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(NetworkParticipant.class).to(NetworkParticipantItemBuilder.class);
            myBinder.addBinding(Country.class).to(CountryItemBuilder.class);
            myBinder.addBinding(Subdivision.class).to(SubdivisionItemBuilder.class);
            myBinder.addBinding(Location.class).to(LocationItemBuilder.class);*/

        }
    }
}

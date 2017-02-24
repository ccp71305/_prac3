package com.inttra.mercury.persistence;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.dynamodb.Transact.TransactWithDocument;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.model.country.Country;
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
import java.util.UUID;

import static org.junit.Assert.assertEquals;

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
        persistenceLayer.addNewCountry(new Country().setId(SAMPLE_UUID_STRING)
                .setStandardName("Country"));

        Country country = (Country) persistenceLayer.getCountryById(SAMPLE_UUID_STRING);
        assertEquals(country.getStandardName(), "Country");
    }

    /**
     * Unit test method for getting country by id
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getCountryById() throws IOException, ParseException {
        persistenceLayer.addNewCountry(new Country().setId(SAMPLE_UUID_STRING)
                .setStandardName("Country"));

        Country country = (Country) persistenceLayer.getCountryById(SAMPLE_UUID_STRING);
        assertEquals(country.getStandardName(), "Country");
    }

    /**
     * Unit test method for getting a country by Standard Name
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getCountry() throws IOException, ParseException {
        persistenceLayer.addNewCountry(new Country().setId(SAMPLE_UUID_STRING)
                .setStandardName("Country"));

        Country country = (Country) persistenceLayer.getCountry("Country");
        assertEquals(country.getStandardName(), "Country");
    }


    /**
     * Guice Configuration
     */
    private static class MyModule extends AbstractModule {

        protected void configure() {
            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

            bind(ICountryDao.class).to(CountryDaoImpl.class);
    //      bind(ITransact.class).to(TransactWithMapper.class);
            bind(new TypeLiteral<com.inttra.mercury.connectors.db.ITransact<Country>>() {
            }).to(new TypeLiteral<TransactWithDocument<Country>>() {
            });
            MapBinder<String, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), String.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(NetworkParticipant.class.getName()).to(NetworkParticipantItemBuilder.class);
            myBinder.addBinding(Country.class.getName()).to(CountryItemBuilder.class);
            myBinder.addBinding(Subdivision.class.getName()).to(SubdivisionItemBuilder.class);
            myBinder.addBinding(Location.class.getName()).to(LocationItemBuilder.class);

        }
    }
}

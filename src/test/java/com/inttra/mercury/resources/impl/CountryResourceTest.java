package com.inttra.mercury.resources.impl;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.dynamodb.transact.TransactWithDocument;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.dynamodb.builder.country.CountryItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.location.LocationItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.persistence.ICountryDao;
import com.inttra.mercury.persistence.impl.CountryDaoImpl;
import com.inttra.mercury.resources.ICountryResource;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Test Class for Country Resource
 * Created by rnd001 on 2/23/2017.
 */
public class CountryResourceTest {

    private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";

    private ICountryResource instance;

    @Before
    public void setUp() throws Exception {
        Injector injector = Guice.createInjector(new MyModule());
        instance = injector.getInstance(ICountryResource.class);
    }

    @Test
    public void addNewCountry() throws Exception {
        instance.addNewCountry(new Country().setId(SAMPLE_UUID_STRING)
                .setStandardName("Country"));

        Country country = (Country) instance.getCountryById(SAMPLE_UUID_STRING);
        assertEquals(country.getStandardName(), "Country");
    }

    @Test
    public void getCountryById() throws Exception {
        instance.addNewCountry(new Country().setId(SAMPLE_UUID_STRING)
                .setStandardName("Country"));

        Country country = (Country) instance.getCountryById(SAMPLE_UUID_STRING);
        assertEquals(country.getStandardName(), "Country");
    }

    @Test
    public void getCountry() throws Exception {
        instance.addNewCountry(new Country().setId(SAMPLE_UUID_STRING)
                .setStandardName("Country"));

        Country country = (Country) instance.getCountry("Country");
        assertEquals(country.getStandardName(), "Country");
    }

    /**
     * Guice Setup
     */
    private static class MyModule extends AbstractModule {
        protected void configure() {
            bind(ICountryResource.class).to(CountryResource.class);
            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

            bind(ICountryDao.class).to(CountryDaoImpl.class);
            bind(new TypeLiteral<ITransact<Country>>() {}).to(new TypeLiteral<TransactWithDocument<Country>>() {});
            MapBinder<String, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), String.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(NetworkParticipant.class.getName()).to(NetworkParticipantItemBuilder.class);
            myBinder.addBinding(Country.class.getName()).to(CountryItemBuilder.class);
            myBinder.addBinding(com.inttra.mercury.model.subdivision.Subdivision.class.getName()).to(SubdivisionItemBuilder.class);
            myBinder.addBinding(com.inttra.mercury.model.location.Location.class.getName()).to(LocationItemBuilder.class);

        }
    }

}
package com.inttra.mercury.resources.impl;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.AppInjectorTest;
import com.inttra.mercury.base.IntegrationTest;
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
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.persistence.ICountryDao;
import com.inttra.mercury.persistence.impl.CountryDaoImpl;
import com.inttra.mercury.resources.ICountryResource;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.UUID;

import static org.junit.Assert.assertEquals;

/**
 * Test Class for Country Resource
 * Created by rnd001 on 2/23/2017.
 */
@Category(IntegrationTest.class)
public class CountryResourceTest {

    private static ICountryResource instance;

    @BeforeClass
    public static void before() {
        //NOTE: Using generic Test AppInjector for Guice Configurations
        // If different injector config needed for tests - create different injector here...
        final Injector injector = Guice.createInjector(new AppInjectorTest());
        instance = injector.getInstance(ICountryResource.class);
    }

    @Test
    public void addNewCountry() throws Exception {
        String id = UUID.randomUUID().toString();
        instance.addNewCountry(new Country().setId(id)
                .setStandardName("Country"));

        Country country = (Country) instance.getCountryById(id);
        assertEquals(country.getStandardName(), "Country");
    }

    @Test
    public void getCountryById() throws Exception {
        String id = UUID.randomUUID().toString();
        instance.addNewCountry(new Country().setId(id)
                .setStandardName("Country"));

        Country country = (Country) instance.getCountryById(id);
        assertEquals(country.getStandardName(), "Country");
    }

    @Test
    public void getCountry() throws Exception {
        String id = UUID.randomUUID().toString();
        instance.addNewCountry(new Country().setId(id)
                .setStandardName("Country"));

        Country country = (Country) instance.getCountry("Country");
        assertEquals(country.getStandardName(), "Country");
    }

}
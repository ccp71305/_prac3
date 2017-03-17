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
import com.inttra.mercury.persistence.ISubdivisionDao;
import com.inttra.mercury.persistence.impl.SubdivisionDaoImpl;
import com.inttra.mercury.resources.ISubdivisionResource;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.UUID;

import static org.junit.Assert.assertEquals;

/**
 * Test Class for Subdivision Resource
 * Created by rnd001 on 2/23/2017.
 */
@Category(IntegrationTest.class)
public class SubdivisionResourceTest {

    private static ISubdivisionResource instance;

    @BeforeClass
    public static void before() {
        //NOTE: Using generic Test AppInjector for Guice Configurations
        // If different injector config needed for tests - create different injector here...
        final Injector injector = Guice.createInjector(new AppInjectorTest());
        instance = injector.getInstance(ISubdivisionResource.class);
    }

    @Test
    public void addNewSubdivision() throws Exception {
        String id = UUID.randomUUID().toString();
        instance.addNewSubdivision(new Subdivision().setId(id)
                .setStandardName("Subdivision"));

        Subdivision subdivision = (Subdivision) instance.getSubdivisionById(id);
        assertEquals(subdivision.getStandardName(), "Subdivision");
    }

    @Test
    public void getSubdivisionById() throws Exception {
        String id = UUID.randomUUID().toString();
        instance.addNewSubdivision(new Subdivision().setId(id)
                .setStandardName("Subdivision"));

        Subdivision subdivision = (Subdivision) instance.getSubdivisionById(id);
        assertEquals(subdivision.getStandardName(), "Subdivision");
    }

    @Test
    public void getSubdivision() throws Exception {
        String id = UUID.randomUUID().toString();
        instance.addNewSubdivision(new Subdivision().setId(id)
                .setStandardName("Subdivision"));
        
        Subdivision subdivision = (Subdivision) instance.getSubdivision("Subdivision");
        assertEquals(subdivision.getStandardName(), "Subdivision");
    }

    /**
     * Guice Setup
     */
    private static class MyModule extends AbstractModule {
        protected void configure() {
            bind(ISubdivisionResource.class).to(SubdivisionResource.class);
            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);

            bind(ISubdivisionDao.class).to(SubdivisionDaoImpl.class);
            bind(new TypeLiteral<ITransact<Subdivision>>() {}).to(new TypeLiteral<TransactWithDocument<Subdivision>>() {});
            MapBinder<Class, IDynamoDBItemBuilder> myBinder = MapBinder.newMapBinder(binder(), Class.class, IDynamoDBItemBuilder.class);
            myBinder.addBinding(NetworkParticipant.class).to(NetworkParticipantItemBuilder.class);
            myBinder.addBinding(Country.class).to(CountryItemBuilder.class);
            myBinder.addBinding(Subdivision.class).to(SubdivisionItemBuilder.class);
            myBinder.addBinding(Location.class).to(LocationItemBuilder.class);

        }
    }

}
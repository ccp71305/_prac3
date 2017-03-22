package com.inttra.mercury.persistence;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.AppInjectorTest;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.connectors.db.aurora.transact.TransactWithSQL;
import com.inttra.mercury.connectors.db.dynamodb.transact.TransactWithDocument;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.mongo.FakeMongoTransact;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.aurora.builder.country.CountryMyBatisQueryBuilder;
import com.inttra.mercury.model.aurora.builder.networkparticipant.NetworkParticipantMyBatisQueryBuilder;
import com.inttra.mercury.model.aurora.builder.subdivision.SubdivisionMyBatisQueryBuilder;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.country.CountryIdentifierType;
import com.inttra.mercury.model.dynamodb.builder.country.CountryItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.location.LocationItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.model.subdivision.SubdivisionIdentifierType;
import com.inttra.mercury.persistence.impl.CountryDaoImpl;
import com.inttra.mercury.persistence.impl.SubdivisionDaoImpl;
import com.inttra.mercury.resources.ISubdivisionResource;
import com.inttra.mercury.resources.impl.SubdivisionResource;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;


/**
 * SubdivisionDaoImplTest - Test for Country Resource Persistence via ISubdivisionDao
 */
@Category(IntegrationTest.class)
public class SubdivisionDaoImplTest {

    private static final String SAMPLE_UUID_STRING = "9705c61e-6152-46f0-9904-f2d05d1ad866";
    private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);
    private static ISubdivisionDao persistenceLayer;

    @BeforeClass
    public static void before() {
        //NOTE: Using generic Test AppInjector for Guice Configurations
        // If different injector config needed for tests - create different injector here...
        final Injector injector = Guice.createInjector(new AppInjectorTest());
        persistenceLayer = injector.getInstance(ISubdivisionDao.class);
    }

    /**
     * Unit test for adding Sub Division
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void addNewSubdivision() throws IOException, ParseException {
        String id = UUID.randomUUID().toString();
        String identifier_id = UUID.randomUUID().toString();
        String aka_id = UUID.randomUUID().toString();

        addSubdivision(id, identifier_id, aka_id);

        Subdivision subdivision = getSubdivision(id);

        assertEquals(subdivision.getStandardName(), "New Jersey");
        assertEquals(subdivision.getIdentifiers().size(), 1);
        assertEquals(subdivision.getAka().size(), 1);
        assertEquals(subdivision.getIdentifiers().get(0).getValue(), "NJ");
        assertEquals(subdivision.getAka().get(0).getValue(), "New J");
    }

    private void addSubdivision(String id, String identifier_id, String aka_id) throws IOException, ParseException {
        Identifier<SubdivisionIdentifierType> subdivisionIdentifierTypeIdentifier = new Identifier<SubdivisionIdentifierType>();
        subdivisionIdentifierTypeIdentifier.setId(identifier_id).setValue("NJ").setType(SubdivisionIdentifierType.ISO3166_2);

        List<Identifier<SubdivisionIdentifierType>> identifierList = new ArrayList<Identifier<SubdivisionIdentifierType>>();
        identifierList.add(subdivisionIdentifierTypeIdentifier);

        Aka aka = new Aka();
        aka.setId(aka_id).setValue("New J").setActive(true);

        List<Aka> akaList = new ArrayList<Aka>();
        akaList.add(aka);

        persistenceLayer.addNewSubdivision(new Subdivision().setId(id)
              .setStandardName("New Jersey")
              .setStatus("active")
              .setIdentifiers(identifierList)
              .setAka(akaList)
        );
    }

    /**
     * Unit test for getting Subdivision resource by id
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getSubdivisionById() throws IOException, ParseException {
        String id = UUID.randomUUID().toString();
        String identifier_id = UUID.randomUUID().toString();
        String aka_id = UUID.randomUUID().toString();

        addSubdivision(id, identifier_id, aka_id);

        Subdivision subdivision = getSubdivision(id);
        assertEquals(subdivision.getStandardName(), "New Jersey");
        assertEquals(subdivision.getIdentifiers().size(), 1);
        assertEquals(subdivision.getAka().size(), 1);
        assertEquals(subdivision.getIdentifiers().get(0).getValue(), "NJ");
        assertEquals(subdivision.getAka().get(0).getValue(), "New J");
    }

    private Subdivision getSubdivision(String id) throws IOException, ParseException {
        return (Subdivision) persistenceLayer.getSubdivisionById(id);
    }

    /**
     * Unit test for getting Subdivision resource by Standard Name
     * @throws IOException
     * @throws ParseException
     */
    @Test
    public void getSubdivision() throws IOException, ParseException {
        String id = UUID.randomUUID().toString();

        persistenceLayer.addNewSubdivision(new Subdivision().setId(id)
                .setStandardName("Subdivision"));

        List<Subdivision> subdivisions = persistenceLayer.getSubdivision("Subdivision");
        assertEquals(subdivisions.get(0).getStandardName(), "Subdivision");
    }

}

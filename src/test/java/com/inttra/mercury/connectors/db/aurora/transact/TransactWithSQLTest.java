package com.inttra.mercury.connectors.db.aurora.transact;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.AppInjectorTest;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.connectors.db.dynamodb.builder.IDynamoDBItemBuilder;
import com.inttra.mercury.connectors.db.dynamodb.client.IAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.client.RemoteAmazonDynamoDBClient;
import com.inttra.mercury.connectors.db.dynamodb.transact.TransactWithDocument;
import com.inttra.mercury.connectors.db.dynamodb.transact.TransactWithDocumentTest;
import com.inttra.mercury.model.aurora.builder.networkparticipant.NetworkParticipantMyBatisQueryBuilder;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.model.dynamodb.builder.country.CountryItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.location.LocationItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.networkparticipant.NetworkParticipantItemBuilder;
import com.inttra.mercury.model.dynamodb.builder.subdivision.SubdivisionItemBuilder;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.model.networkparticipant.Address;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.subdivision.Subdivision;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;

/**
 * Created by rnd001 on 3/1/2017.
 */
@Category(IntegrationTest.class)
public class TransactWithSQLTest {
    protected static ITransact<NetworkParticipant> transact;

    @BeforeClass
    public static void before() {
        //NOTE: Using generic Test AppInjector for Guice Configurations
        // If different injector config needed for tests - create different injector here...
        final Injector injector = Guice.createInjector(new AppInjectorTest());
        transact = injector.getInstance(ITransact.class);
    }

    @Test
    public void insert() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();
        // Build Network Participant
        insert(id, addressId);

    }

    private void insert(String id, String addressId) throws java.text.ParseException {
        NetworkParticipant networkParticipant = new NetworkParticipant()
              .setId(id)
              .setType("Type 1")
              .setGlobalId("Globe Theater")
              .setName("Name")
              .setName1("Name 1")
              .setName2("Name 2")
              .setStatus("Status")
              .setStatusDateUtc(new GregorianCalendar(1967, 11, 29).getTime())
              .setCreatedDateUtc(new GregorianCalendar(2017, 11, 29).getTime())
              .setCreatedBy("Created By")
              .setLastModifiedDateUtc(new GregorianCalendar(2027, 11, 29).getTime())
              .setLastModifiedBy("Modified By")
              .setAddress(new Address().setId(addressId).setStreet1("1313 Mockingbird Lane"));

        // Insert in to Dynamo
        transact.insert(networkParticipant);

        // Retrieve Network Participant to assert insert in to Dynamo DB
        NetworkParticipant networkParticipant2 = new NetworkParticipant()
              .setId(id);

        NetworkParticipant networkParticipant1 = (NetworkParticipant) transact.select(networkParticipant2);

        assertEquals(networkParticipant.getId(), networkParticipant1.getId());
        assertEquals(networkParticipant1.getName1(), "Name 1");
        assertEquals(networkParticipant1.getAddress().getStreet1(), "1313 Mockingbird Lane");
    }

    @Test
    public void update() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();
        // Build Network Participant
        insert(id, addressId);

        NetworkParticipant networkParticipant = new NetworkParticipant()
              .setId(id)
              .setType("Type 1")
              .setGlobalId("New Id")
              .setName("Name")
              .setName1("Name 1")
              .setName2("Name 2")
              .setStatus("Status")
              .setStatusDateUtc(new GregorianCalendar(1967, 11, 29).getTime())
              .setLastModifiedDateUtc(new GregorianCalendar(2027, 11, 29).getTime())
              .setLastModifiedBy("Modified By")
              .setAddress(new Address().setId(addressId).setStreet1("35 WinterHill Dr"));

        transact.update(networkParticipant);

        NetworkParticipant networkParticipant2 = new NetworkParticipant()
              .setId(id);

        NetworkParticipant networkParticipant1 = (NetworkParticipant) transact.select(networkParticipant2);

        assertEquals(networkParticipant.getId(), networkParticipant1.getId());
        assertEquals(networkParticipant1.getGlobalId(), networkParticipant.getGlobalId());
        assertEquals(networkParticipant1.getAddress().getStreet1(), networkParticipant.getAddress().getStreet1());

    }

    @Test
    public void update_SkipNulls() throws Exception {

    }

    @Test
    public void update_Append_SkipNulls() throws Exception {

    }

    @Test
    public void select() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();
        // Build Network Participant
        insert(id, addressId);
    }

    @Test
    public void selectMultiple() throws Exception {
        NetworkParticipant networkParticipant2 = new NetworkParticipant()
              .setName("Name");

        List<NetworkParticipant> networkParticipantList = transact.select(networkParticipant2, new HashMap<String, String>(), new HashMap<String, String>(), "");
        assertTrue(networkParticipantList.size() > 1);
    }

    @Test
    public void delete() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();

        // Build Network Participant
        insert(id, addressId);

        // Retrieve Network Participant to assert insert in to Aurora
        NetworkParticipant networkParticipant2 = new NetworkParticipant().setId(id);

        // Delete
        transact.delete(networkParticipant2);

        // Assert Delete
        assertNull(transact.select(networkParticipant2));
    }

}
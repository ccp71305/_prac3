package com.inttra.mercury.connectors.db.aurora.transact;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.AppInjectorTest;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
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
        Address address = new Address();
        address.setId(addressId);
        address.setStreet1("1313 Mockingbird Lane");

        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(id);
        networkParticipant.setType("Type 1");
        networkParticipant.setGlobalId("Globe Theater");
        networkParticipant.setName("Name");
        networkParticipant.setName1("Name 1");
        networkParticipant.setName2("Name 2");
        networkParticipant.setStatus("Status");
        networkParticipant.setStatusDateUtc(new GregorianCalendar(1967, 11, 29).getTime());
        networkParticipant.setCreatedDateUtc(new GregorianCalendar(2017, 11, 29).getTime());
        networkParticipant.setCreatedBy("Created By");
        networkParticipant.setLastModifiedDateUtc(new GregorianCalendar(2027, 11, 29).getTime());
        networkParticipant.setLastModifiedBy("Modified By");
        networkParticipant.setAddress(address);

        // Insert in to Dynamo
        transact.insert(networkParticipant);

        // Retrieve Network Participant to assert insert in to DB
        NetworkParticipant networkParticipant2 = new NetworkParticipant();
        networkParticipant2.setId(id);

        NetworkParticipant networkParticipant1 = transact.select(networkParticipant2);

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

        Address address = new Address();
        address.setId(addressId);
        address.setStreet1("35 WinterHill Dr");

        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(id);
        networkParticipant.setType("Type 1");
        networkParticipant.setGlobalId("New Id");
        networkParticipant.setName("Name");
        networkParticipant.setName1("Name 1");
        networkParticipant.setName2("Name 2");
        networkParticipant.setStatus("Status");
        networkParticipant.setStatusDateUtc(new GregorianCalendar(1967, 11, 29).getTime());
        networkParticipant.setLastModifiedDateUtc(new GregorianCalendar(2027, 11, 29).getTime());
        networkParticipant.setLastModifiedBy("Modified By");
        networkParticipant.setAddress(address);

        transact.update(networkParticipant);

        NetworkParticipant networkParticipant2 = new NetworkParticipant();
        networkParticipant2.setId(id);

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
        NetworkParticipant networkParticipant2 = new NetworkParticipant();
        networkParticipant2.setName("Name");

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
        NetworkParticipant networkParticipant2 = new NetworkParticipant();
        networkParticipant2.setId(id);

        // Delete
        transact.delete(networkParticipant2);

        // Assert Delete
        assertNull(transact.select(networkParticipant2));
    }

}
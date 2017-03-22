package com.inttra.mercury.connectors.db.dynamodb.transact;

import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.model.networkparticipant.Address;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import java.util.GregorianCalendar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * AbstractTransactTest
 *
 * Method Order enforced to enable delete/ clean up after test - need to be refactored to avoid ordered execution
 *
 * Created by rnd001 on 2/14/2017.
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public abstract class AbstractTransactTest {

    protected static ITransact<NetworkParticipant> transact;

    /**
     * Unit test for testing insert in to Dynamo DB
     * @throws Exception
     */
    @Test
    public void t1_insert() throws Exception {

        // Build Network Participant
        NetworkParticipant networkParticipant = new NetworkParticipant()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867")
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
                .setAddress(new Address().setStreet1("1313 Mockingbird Lane"));

        // Insert in to Dynamo
        transact.insert(networkParticipant);

        // Retrieve Network Participant to assert insert in to Dynamo DB
        NetworkParticipant networkParticipant2 = new NetworkParticipant()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867");

        NetworkParticipant networkParticipant1 = (NetworkParticipant) transact.select(networkParticipant2);

        assertEquals(networkParticipant.getId(), networkParticipant1.getId());
        assertEquals(networkParticipant1.getName1(), "Name 1");
        assertEquals(networkParticipant1.getAddress().getStreet1(), "1313 Mockingbird Lane");
    }

    /**
     * Unit test for selecting from Dynamo DB table
     * @throws Exception
     */
    @Test
    public void t2_select() throws Exception {

        NetworkParticipant networkParticipant2 = new NetworkParticipant()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867");

        NetworkParticipant networkParticipant1 = (NetworkParticipant) transact.select(networkParticipant2);
        assertEquals(networkParticipant1.getId(), networkParticipant2.getId());
        assertEquals(networkParticipant1.getName(), "Name");
        assertEquals(networkParticipant1.getAddress().getStreet1(), "1313 Mockingbird Lane");
        assertEquals(networkParticipant1.getLastModifiedBy(), "Modified By");
    }

    /**
     * Unit test for Updating a Item in Dynamo DB Table
     * @throws Exception
     */
    @Test
    public void t3_update() throws Exception {
        NetworkParticipant networkParticipant2 = new NetworkParticipant()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867");

        NetworkParticipant networkParticipant = (NetworkParticipant) transact.select(networkParticipant2);
        System.out.println(networkParticipant.getId());
        networkParticipant
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867")
                .setType("Type 1")
                .setGlobalId("Globe Theater")
                .setName("Name")
                .setName1("")
                .setName2("")
                .setStatus("Status")
                .setStatusDateUtc(new GregorianCalendar(1967, 11, 29).getTime())
                .setLastModifiedDateUtc(new GregorianCalendar(2027, 11, 29).getTime())
                .setLastModifiedBy("Modified By")
                .setAddress(new Address().setStreet1("35 Winterhill Dr"));

        // Update Resource
        transact.update(networkParticipant);

        // Fetch to assert Update
        NetworkParticipant networkParticipant1 = (NetworkParticipant) transact.select(networkParticipant2);

        assertEquals(networkParticipant.getId(), networkParticipant1.getId());
        assertEquals(networkParticipant1.getName1(), null);
        assertEquals(networkParticipant1.getAddress().getStreet1(), "35 Winterhill Dr");
    }

    /**
     * Unit test for updating a resource in Dynamo DB (Nulls in incoming object ignored when updating
     * @throws Exception
     */
    @Test
    public void t4_update_SkipNulls() throws Exception {

        NetworkParticipant networkParticipant2 = new NetworkParticipant()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867");

        NetworkParticipant networkParticipant3 = (NetworkParticipant) transact.select(networkParticipant2);

        NetworkParticipant networkParticipant = new NetworkParticipant()
                .setId(networkParticipant3.getId())
                .setLastModifiedBy("Update Not Null").setVersion(new Long(2))
                .setVersion(networkParticipant3.getVersion());

        // Update ignoring NULLS
        transact.update_SkipNulls(networkParticipant);

        // Retrieve to validate
        NetworkParticipant networkParticipant1 = (NetworkParticipant) transact.select(networkParticipant2);

        assertEquals(networkParticipant.getId(), networkParticipant1.getId());
        assertEquals(networkParticipant1.getName(), "Name");
        assertEquals(networkParticipant1.getAddress().getStreet1(), "35 Winterhill Dr");
        assertEquals(networkParticipant1.getLastModifiedBy(), "Update Not Null");

    }

    /**
     * Unit test for Append to existing Set of a resource
     * @throws Exception
     */
    @Test
    public void t5_update_Append_SkipNulls() throws Exception {
        // TODO: To be written when Set Object is available
    }

    /**
     * Unit test for selecting multiple entities from a Table
     * @throws Exception
     */
    @Test
    public void t6_selectMultiple() throws Exception {
        // TODO: To be written when Multi Condition is implemented
    }

    /**
     * Unit test to delete a resource
     * @throws Exception
     */
    @Test
    public void t7_delete() throws Exception {
        NetworkParticipant networkParticipant2 = new NetworkParticipant()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867");

        NetworkParticipant networkParticipant1 = (NetworkParticipant) transact.select(networkParticipant2);

        transact.delete(networkParticipant1);

        NetworkParticipant networkParticipant = (NetworkParticipant) transact.select(networkParticipant2);

        assertNull(networkParticipant);

    }
}

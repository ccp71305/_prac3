package com.inttra.mercury.connectors.db.dynamodb.transact;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

/**
 * AbstractTransactTest
 *
 * Method Order enforced to enable delete/ clean up after test - need to be refactored to avoid ordered execution
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public abstract class AbstractTransactTest {

    protected static ITransact<IntegrationProfile> transact;

    /**
     * Unit test for testing insert in to Dynamo DB
     * @throws Exception
     */
    @Test
    public void t1_insert() throws Exception {

        // Build Network Participant
        IntegrationProfile networkParticipant = new IntegrationProfile()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867")
                .setName("Name");

        // Insert in to Dynamo
        transact.insert(networkParticipant);

        // Retrieve Network Participant to assert insert in to Dynamo DB
        IntegrationProfile networkParticipant2 = new IntegrationProfile()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867");

        IntegrationProfile integrationProfile1 = transact.select(networkParticipant2);

        assertEquals(networkParticipant.getId(), integrationProfile1.getId());
    }

    /**
     * Unit test for selecting from Dynamo DB table
     * @throws Exception
     */
    @Test
    public void t2_select() throws Exception {

        IntegrationProfile networkParticipant2 = new IntegrationProfile()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867");

        IntegrationProfile networkParticipant1 = transact.select(networkParticipant2);
        assertEquals(networkParticipant1.getId(), networkParticipant2.getId());
        assertEquals(networkParticipant1.getName(), "Name");
    }

    /**
     * Unit test for Updating a Item in Dynamo DB Table
     * @throws Exception
     */
    @Test
    public void t3_update() throws Exception {
        IntegrationProfile networkParticipant2 = new IntegrationProfile()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867");

        IntegrationProfile networkParticipant = transact.select(networkParticipant2);
        System.out.println(networkParticipant.getId());
        networkParticipant
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867")
                .setName("Name");

        // Update Resource
        transact.update(networkParticipant);

        // Fetch to assert Update
        IntegrationProfile networkParticipant1 = transact.select(networkParticipant2);

        assertEquals(networkParticipant.getId(), networkParticipant1.getId());
    }

    /**
     * Unit test for updating a resource in Dynamo DB (Nulls in incoming object ignored when updating
     * @throws Exception
     */
    @Test
    public void t4_update_SkipNulls() throws Exception {

        IntegrationProfile networkParticipant2 = new IntegrationProfile()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867");

        IntegrationProfile networkParticipant3 = transact.select(networkParticipant2);

        IntegrationProfile networkParticipant = new IntegrationProfile()
                .setId(networkParticipant3.getId());

        // Update ignoring NULLS
        transact.update_SkipNulls(networkParticipant);

        // Retrieve to validate
        IntegrationProfile networkParticipant1 = transact.select(networkParticipant2);

        assertEquals(networkParticipant.getId(), networkParticipant1.getId());
        assertEquals(networkParticipant1.getName(), "Name");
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
        IntegrationProfile networkParticipant2 = new IntegrationProfile()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867");

        IntegrationProfile networkParticipant1 = transact.select(networkParticipant2);

        transact.delete(networkParticipant1);

        IntegrationProfile networkParticipant = transact.select(networkParticipant2);

        assertNull(networkParticipant);

    }
}

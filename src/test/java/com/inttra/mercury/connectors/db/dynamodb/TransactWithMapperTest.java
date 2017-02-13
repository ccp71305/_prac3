package com.inttra.mercury.connectors.db.dynamodb;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.mongo.FakeMongoTransact;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.model.networkparticipant.Address;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import com.inttra.mercury.persistence.NetworkParticipantDaoImplTest;
import com.inttra.mercury.persistence.impl.NetworkParticipantDaoImpl;
import com.inttra.mercury.resources.INetworkParticipantResource;
import com.inttra.mercury.resources.impl.NetworkParticipantResource;
import org.junit.*;
import org.junit.runners.MethodSorters;

import java.util.GregorianCalendar;

import static org.junit.Assert.*;

/**
 * Created by rnd001 on 2/10/2017.
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TransactWithMapperTest {

    @Inject
    private static ITransact transact;

    @BeforeClass
    public static void setUp() throws Exception {

        final Injector injector = Guice.createInjector(new TransactWithMapperTest.MyModule());
        transact = injector.getInstance(ITransact.class);

    }

    @AfterClass
    public static void tearDown() throws Exception {

    }

    @Test
    public void t1_insert() throws Exception {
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

        transact.insert(networkParticipant);

        NetworkParticipant networkParticipant1 = (NetworkParticipant) transact.select(networkParticipant);
        assertEquals(networkParticipant.getId(), networkParticipant1.getId());
        assertEquals(networkParticipant1.getName1(), "Name 1");
        assertEquals(networkParticipant1.getAddress().getStreet1(), "1313 Mockingbird Lane");
    }

    @Test
    public void t2_update() throws Exception {
        NetworkParticipant networkParticipant = new NetworkParticipant()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867")
                .setType("Type 1")
                .setGlobalId("Globe Theater")
                .setName("Name")
                .setStatus("Status")
                .setStatusDateUtc(new GregorianCalendar(1967, 11, 29).getTime())
                .setCreatedDateUtc(new GregorianCalendar(2017, 11, 29).getTime())
                .setCreatedBy("Created By")
                .setLastModifiedDateUtc(new GregorianCalendar(2027, 11, 29).getTime())
                .setLastModifiedBy("Modified By")
                .setVersion(new Long(1))
                .setAddress(new Address().setStreet1("65 Summerhill Dr.")
                );

        transact.update(networkParticipant);

        NetworkParticipant networkParticipant2 = new NetworkParticipant()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867");

        NetworkParticipant networkParticipant1 = (NetworkParticipant) transact.select(networkParticipant2);
        assertEquals(networkParticipant.getId(), networkParticipant1.getId());
        assertEquals(networkParticipant1.getName1(), null);
        assertEquals(networkParticipant1.getAddress().getStreet1(), "65 Summerhill Dr.");
    }

    @Test
    public void t3_update_SkipNulls() throws Exception {

        NetworkParticipant networkParticipant = new NetworkParticipant()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867")
                .setLastModifiedBy("Update Not Null").setVersion(new Long(2));

        transact.update_SkipNulls(networkParticipant);

        NetworkParticipant networkParticipant2 = new NetworkParticipant()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867");

        NetworkParticipant networkParticipant1 = (NetworkParticipant) transact.select(networkParticipant2);
        assertEquals(networkParticipant.getId(), networkParticipant1.getId());
        assertEquals(networkParticipant1.getName(), "Name");
        assertEquals(networkParticipant1.getAddress().getStreet1(), "65 Summerhill Dr.");
        assertEquals(networkParticipant1.getLastModifiedBy(), "Update Not Null");

    }

    @Test
    public void t4_update_Append_SkipNulls() throws Exception {
        // TODO: To be written when Set Object is available
    }

    @Test
    public void t5_select() throws Exception {

        NetworkParticipant networkParticipant2 = new NetworkParticipant()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867");

        NetworkParticipant networkParticipant1 = (NetworkParticipant) transact.select(networkParticipant2);
        assertEquals(networkParticipant1.getId(), networkParticipant2.getId());
        assertEquals(networkParticipant1.getName(), "Name");
        assertEquals(networkParticipant1.getAddress().getStreet1(), "65 Summerhill Dr.");
        assertEquals(networkParticipant1.getLastModifiedBy(), "Update Not Null");
    }

    @Test
    public void t6_selectMultiple() throws Exception {
        // TBW
    }

    @Test
    public void t7_delete() throws Exception {
        NetworkParticipant networkParticipant2 = new NetworkParticipant()
                .setId("9705c61e-6152-46f0-9904-f2d05d1ad867");

        NetworkParticipant networkParticipant1 = (NetworkParticipant) transact.select(networkParticipant2);

        transact.delete(networkParticipant1);

        NetworkParticipant networkParticipant = (NetworkParticipant) transact.select(networkParticipant2);

        assertNull(networkParticipant);

    }

    private static class MyModule extends AbstractModule {
        protected void configure() {
            bind(com.inttra.mercury.connectors.db.ITransact.class).to(TransactWithMapper.class);
        }
    }

}
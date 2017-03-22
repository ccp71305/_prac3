package com.inttra.mercury.connectors.db.aurora.transact;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisQueryBuilder;
import com.inttra.mercury.model.aurora.builder.integrationprofile.IntegrationProfileMyBatisQueryBuilder;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * Created by rnd001 on 3/1/2017.
 */
public class TransactWithSQLTest {
    protected static ITransact<IntegrationProfile> transact;

    @BeforeClass
    public static void setUp() throws Exception {
        final Injector injector = Guice.createInjector(new MyModule());
        transact = injector.getInstance(ITransact.class);
    }

    /**
     * Guice Configuration
     */
    private static class MyModule extends AbstractModule {
        protected void configure() {

            bind(ITransact.class).to(TransactWithSQL.class);
            MapBinder<Class, IMyBatisQueryBuilder> myBatisQueryBuilderMap = MapBinder.newMapBinder(binder(), Class.class, IMyBatisQueryBuilder.class);
            myBatisQueryBuilderMap.addBinding(IntegrationProfile.class).to(IntegrationProfileMyBatisQueryBuilder.class);

        }
    }

    @Test
    public void insert() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();
        // Build Network Participant
        insert(id, addressId);

    }

    private void insert(String id, String addressId) throws java.text.ParseException {
        IntegrationProfile integrationProfile = new IntegrationProfile()
              .setId(id)
              .setName("Name");

        // Insert in to Dynamo
        transact.insert(integrationProfile);

        // Retrieve Network Participant to assert insert in to Dynamo DB
        IntegrationProfile networkParticipant2 = new IntegrationProfile()
              .setId(id);

        IntegrationProfile networkParticipant1 = (IntegrationProfile) transact.select(networkParticipant2);

        assertEquals(integrationProfile.getId(), networkParticipant1.getId());
    }

    @Test
    public void update() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();
        // Build Network Participant
        insert(id, addressId);

        IntegrationProfile networkParticipant = new IntegrationProfile()
              .setId(id);

        transact.update(networkParticipant);

        IntegrationProfile networkParticipant2 = new IntegrationProfile()
              .setId(id);

        IntegrationProfile networkParticipant1 = (IntegrationProfile) transact.select(networkParticipant2);

        assertEquals(networkParticipant.getId(), networkParticipant1.getId());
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
        IntegrationProfile networkParticipant2 = new IntegrationProfile()
              .setName("Name");

        List<IntegrationProfile> networkParticipantList = transact.select(networkParticipant2, new HashMap<String, String>(), new HashMap<String, String>(), "");
        assertTrue(networkParticipantList.size() > 1);
    }

    @Test
    public void delete() throws Exception {
        String id = UUID.randomUUID().toString();
        String addressId = UUID.randomUUID().toString();

        // Build Network Participant
        insert(id, addressId);

        // Retrieve Network Participant to assert insert in to Aurora
        IntegrationProfile networkParticipant2 = new IntegrationProfile().setId(id);

        // Delete
        transact.delete(networkParticipant2);

        // Assert Delete
        assertNull(transact.select(networkParticipant2));
    }

}
package com.inttra.mercury.clients.persistence;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.clients.model.Status;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapperReadOnly;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.clients.model.ClientRole;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.utils.misc.RandomGenerator;
import org.apache.ibatis.exceptions.PersistenceException;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 *
 */
@Category(IntegrationTest.class)
public class ClientDaoTest {

    private static ClientDao persistenceLayer;

    private static Client expectedClientResult;

    private static Client expectedClientResultForRole;

    private static List<String> clientIds = null;

    private static List<String> clientRoles = new ArrayList<>();

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(ClientMapper.class, EntitlementsMapper.class, ClientMapperReadOnly.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(ClientDao.class);
        expectedClientResult = Client.builder().clientId("1").clientName("Test").clientSecret("Secret").clientType("Application").status("Active").networkParticipantId(119).build();
        expectedClientResultForRole = Client.builder().clientId("2").clientName("Test").clientSecret("Secret").clientType("Application").status("Active").networkParticipantId(119).build();
        clientIds = new ArrayList<>();

        Client client = persistenceLayer.createClient(expectedClientResultForRole);
        clientIds.add(client.getClientId());


        ClientRole role1 = ClientRole.builder().clientId(expectedClientResultForRole.getClientId()).role("NETWORK_USER").build();
        persistenceLayer.addClientRole(role1);
        clientRoles.add(role1.getRole());

        ClientRole role2 = ClientRole.builder().clientId(expectedClientResultForRole.getClientId()).role("OCEANSCHEDULE_USER").build();
        persistenceLayer.addClientRole(role2);
        clientRoles.add(role2.getRole());
    }

    @Test
    public void createClient() throws Exception {
        expectedClientResult.setClientId("test1");
        Client client = persistenceLayer.createClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClientId());
        assertEquals(expectedClientResult.getClientId(), client.getClientId());
    }

    @Test
    public void updateClient() throws Exception {
        expectedClientResult.setClientId("test2");
        Client client = persistenceLayer.createClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClientId());
        client.setClientName("updated test");
        Client client1 = persistenceLayer.updateClient(client);
        assertEquals("updated test", client.getClientName());
        client.setClientName("Test");
    }

    @Test
    public void getClient() throws Exception {
        expectedClientResult.setClientId("test4");
        Client client = persistenceLayer.createClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClientId());
        String clientId = client.getClientId();

        // By default - active should be returned
        client = persistenceLayer.getClient(clientId);
        assertEquals(client.getStatus(), Status.ACTIVE);

        // Test overloading with active
        client = persistenceLayer.getClient(clientId, Status.ACTIVE);
        assertEquals(client.getStatus(), Status.ACTIVE);

        // By default, inactive should not be returned
        client.setStatus(Status.INACTIVE);
        persistenceLayer.updateClient(client);
        client = persistenceLayer.getClient(clientId);
        assertNull(client);

        // Test overloading with inactive
        client = persistenceLayer.getClient(clientId, Status.INACTIVE);
        assertEquals(client.getStatus(), Status.INACTIVE);
    }

    @Test
    public void getClientRoles() throws Exception {
        List<ClientRole> clientRolesResult = persistenceLayer.getClientRoles(expectedClientResultForRole.getClientId());
        assertEquals(clientRoles.size(), clientRolesResult.size());
        for (ClientRole role : clientRolesResult) {
            assertTrue(clientRoles.contains(role.getRole()));
        }
    }

    @Test
    public void createClientForCompanyId() {
        Client dummyClientWithCompanyId = Client.builder()
                .clientId(String.valueOf(RandomGenerator.generateRandomInt()))
                .clientName("Testing createClientForCompanyId")
                .emailAddress("abc@inttra.com")
                .clientSecret("Secret")
                .clientType("API_Client")
                .status(Status.ACTIVE)
                .tokenExpiryType("FixedTimeout")
                .tokenTtl(1)
                .companyId(1000).build();
        clientIds.add(dummyClientWithCompanyId.getClientId());

        assertEquals(persistenceLayer.createClientForCompanyId(dummyClientWithCompanyId),
                     persistenceLayer.getClient(dummyClientWithCompanyId.getClientId()));
    }

    @Test(expected = PersistenceException.class)
    public void createClientForCompanyIdWithInvalidCompanyId() {
        Client dummyClientWithCompanyId = Client.builder()
                .clientId(String.valueOf(RandomGenerator.generateRandomInt()))
                .clientName("Testing createClientForCompanyIdWithInvalidCompanyId")
                .emailAddress("abc@inttra.com")
                .clientSecret("Secret")
                .clientType("API_Client")
                .status(Status.ACTIVE)
                .tokenExpiryType("FixedTimeout")
                .tokenTtl(1)
                .companyId(1234567890).build();
        clientIds.add(dummyClientWithCompanyId.getClientId());

        persistenceLayer.createClientForCompanyId(dummyClientWithCompanyId);
    }

    @Test
    public void getClientbyCompanyId() {
        Client dummyInactiveClient = Client.builder()
                .clientId(String.valueOf(RandomGenerator.generateRandomInt()))
                .clientName("Testing getClientbyCompanyId")
                .emailAddress("abc@inttra.com")
                .clientSecret("Secret")
                .clientType("API_Client")
                .status(Status.ACTIVE)
                .tokenExpiryType("FixedTimeout")
                .tokenTtl(100)
                .companyId(800002)
                .networkParticipantId(121)
                .build();

        Client dummyActiveClient = Client.builder()
                .clientId(String.valueOf(RandomGenerator.generateRandomInt()))
                .clientName("Testing getClientbyCompanyId")
                .emailAddress("abc@inttra.com")
                .clientSecret("Secret")
                .clientType("API_Client")
                .status(Status.ACTIVE)
                .tokenExpiryType("FixedTimeout")
                .tokenTtl(100)
                .companyId(800002)
                .networkParticipantId(121)
                .build();

        clientIds.add(dummyInactiveClient.getClientId());
        clientIds.add(dummyActiveClient.getClientId());

        persistenceLayer.createClientForCompanyId(dummyInactiveClient);
        persistenceLayer.createClientForCompanyId(dummyActiveClient);

        // Set the dummy inactive client to be inactive since it needs to be created as active first
        dummyInactiveClient.setStatus(Status.INACTIVE);
        persistenceLayer.updateClient(dummyInactiveClient);

        // Check for active results
        List<Client> clientResults = persistenceLayer.getClientbyCompanyId(800002, Status.ACTIVE);
        assertEquals(
                clientResults.stream().filter(clientResult -> clientResult.getClientId().equals(dummyActiveClient.getClientId())).findAny().orElse(null).getStatus(),
                Status.ACTIVE
        );

        // Check for inactive results
        clientResults = persistenceLayer.getClientbyCompanyId(800002, Status.INACTIVE);
        assertEquals(
                clientResults.stream().filter(clientResult -> clientResult.getClientId().equals(dummyInactiveClient.getClientId())).findAny().orElse(null).getStatus(),
                Status.INACTIVE
        );
    }

    @AfterClass
    public static void after() {
        persistenceLayer.deleteClientRoles(expectedClientResultForRole.getClientId());
        for (String clientId : clientIds) {
            persistenceLayer.delete(clientId);
        }
    }

}

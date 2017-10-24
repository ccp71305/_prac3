package com.inttra.mercury.auth.resources;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.ClientRole;
import com.inttra.mercury.auth.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.security.CryptoLib;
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
public class ClientResourceTest {

    public static final String CLIENT_SECRET = "Secret";

    private static ClientResource instance;

    private static Client expectedClientResult;

    private static Client expectedClientResultForRole;

    private static List<String> clientIds = null;

    private static List<String> clientRoles = new ArrayList<>();

    private static CryptoLib cryptoLib = new CryptoLib();

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(ClientMapper.class),
            Collections.emptyList(),
            ServiceName.AUTH
    );

    @BeforeClass
    public static void before() {
        instance = databaseRule.getInstance(ClientResource.class);
        expectedClientResult = Client.builder().clientId("4").clientName("Test").clientSecret(CLIENT_SECRET).clientType("Application").status("Active").build();
        expectedClientResultForRole = Client.builder().clientId("2").clientName("Test").clientSecret("Secret").clientType("Application").status("Active").build();
        clientIds = new ArrayList<>();

        Client client = instance.addClient(expectedClientResultForRole);
        clientIds.add(client.getClientId());

        ClientRole role1 = ClientRole.builder().clientId(expectedClientResultForRole.getClientId()).role("NETWORK_USER").build();

        ClientRole role2 = ClientRole.builder().clientId(expectedClientResultForRole.getClientId()).role("OCEANSCHEDULE_USER").build();

        instance.addClientRole(expectedClientResultForRole.getClientId(), Arrays.asList(role1, role2));
        clientRoles.add(role1.getRole());
        clientRoles.add(role2.getRole());
    }

    @Test
    public void createClient() throws Exception {
        expectedClientResult.setClientId("test1");
        expectedClientResult.setClientSecret(CLIENT_SECRET);
        Client client = instance.addClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClientId());
        assertEquals(expectedClientResult.getClientId(), client.getClientId());
        System.out.println(expectedClientResult.getClientSecret());
        assertTrue(cryptoLib.verifyHash(CLIENT_SECRET, client.getClientSecret()));
    }

    @Test
    public void updateClient() throws Exception {
        expectedClientResult.setClientId("test2");
        expectedClientResult.setClientSecret(CLIENT_SECRET);

        Client client = instance.addClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClientId());

        client.setClientName("updated test");
        client.setClientSecret("NewSecret");
        Client client1 = instance.updateClient(client, client.getClientId());

        assertEquals("updated test", client1.getClientName());
        assertTrue(cryptoLib.verifyHash("NewSecret", client1.getClientSecret()));
        client.setClientName("Test");
    }

    //TODO: Convert DAO to mock & predict the return result count (to replace flaky assert)

    @Test
    public void getClient() throws Exception {
        expectedClientResult.setClientId("test4");
        Client client = instance.addClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClientId());
        Client client1 = instance.getClient(client.getClientId());
        assertEquals(expectedClientResult.getClientName(), client1.getClientName());
    }

    @Test
    public void getClientRoles() throws Exception {
        List<ClientRole> clientRolesResult = instance.getClientRoles(expectedClientResultForRole.getClientId());
        assertEquals(clientRoles.size(), clientRolesResult.size());
        for (ClientRole role : clientRolesResult) {
            assertTrue(clientRoles.contains(role.getRole()));
        }
    }

    @AfterClass
    public static void after() {
        for (String clientId : clientIds) {
            instance.deleteClientRoles(expectedClientResultForRole.getClientId());
            instance.deleteClient(clientId);
        }
    }

}
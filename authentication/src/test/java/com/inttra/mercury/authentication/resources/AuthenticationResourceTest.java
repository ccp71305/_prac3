package com.inttra.mercury.authentication.resources;

import com.inttra.mercury.authentication.model.Client;
import com.inttra.mercury.authentication.persistence.AuthenticationDao;
import com.inttra.mercury.authentication.persistence.mapper.aurora.AuthenticationMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 *
 */
public class AuthenticationResourceTest {

    private static AuthenticationResource instance;

    private static Client expectedClientResult;

    private static List<String> clientIds = null;


    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
          Collections.singleton(AuthenticationMapper.class),
          Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        instance = databaseRule.getInstance(AuthenticationResource.class);
        expectedClientResult = Client.builder().clientId("1").clientName("Test").clientSecret("Secret").clientType("Application").status("Active").build();
        clientIds = new ArrayList<>();
    }

    @Test
    public void createClient() throws Exception {
        expectedClientResult.setClientId("test1");
        Client client = instance.addClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClientId());
        assertEquals(expectedClientResult.getClientId(), client.getClientId());
    }

    @Test
    public void updateClient() throws Exception {
        expectedClientResult.setClientId("test2");
        Client client = instance.addClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClientId());
        client.setClientName("updated test");
        Client client1 = instance.updateClient(client, client.getClientId());
        assertEquals("updated test", client.getClientName());
        client.setClientName("Test");
    }

    //TODO: Convert DAO to mock & predict the return result count (to replace flaky assert)

    @Test
    public void getAllClients() throws Exception {
        expectedClientResult.setClientId("test3");
        Client client = instance.addClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClientId());
        List<Client> clients = instance.getClients();
        assertTrue(clients.size() > 0);
    }

    @Test
    public void getClient() throws Exception {
        expectedClientResult.setClientId("test4");
        Client client = instance.addClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClientId());
        Client client1 = instance.getClient(client.getClientId());
        assertEquals(expectedClientResult.getClientName(), client.getClientName());
    }

    @AfterClass
    public static void after() {
        for (String clientId : clientIds) {
            instance.deleteClient(clientId);
        }
    }

}
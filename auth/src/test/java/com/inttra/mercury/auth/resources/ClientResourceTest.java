package com.inttra.mercury.auth.resources;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 *
 */
@Category(IntegrationTest.class)
public class ClientResourceTest {

    private static ClientResource instance;

    private static Client expectedClientResult;

    private static List<String> clientIds = null;


    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
          Collections.singleton(ClientMapper.class),
          Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        instance = databaseRule.getInstance(ClientResource.class);
        expectedClientResult = Client.builder().client_id("4").client_name("Test").client_secret("Secret").client_type("Application").status("Active").build();
        clientIds = new ArrayList<>();
    }

    @Test
    public void createClient() throws Exception {
        expectedClientResult.setClient_id("test1");
        Client client = instance.addClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClient_id());
        assertEquals(expectedClientResult.getClient_id(), client.getClient_id());
    }

    @Test
    public void updateClient() throws Exception {
        expectedClientResult.setClient_id("test2");
        Client client = instance.addClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClient_id());
        client.setClient_name("updated test");
        Client client1 = instance.updateClient(client, client.getClient_id());
        assertEquals("updated test", client.getClient_name());
        client.setClient_name("Test");
    }

    //TODO: Convert DAO to mock & predict the return result count (to replace flaky assert)

    @Test
    public void getClient() throws Exception {
        expectedClientResult.setClient_id("test4");
        Client client = instance.addClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClient_id());
        Client client1 = instance.getClient(client.getClient_id());
        assertEquals(expectedClientResult.getClient_name(), client.getClient_name());
    }

    @AfterClass
    public static void after() {
        for (String clientId : clientIds) {
            instance.deleteClient(clientId);
        }
    }

}
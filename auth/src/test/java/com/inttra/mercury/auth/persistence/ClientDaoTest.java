package com.inttra.mercury.auth.persistence;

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
public class ClientDaoTest {

    private static ClientDao persistenceLayer;

    private static Client expectedClientResult;

    private static List<String> clientIds = null;


    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
          Collections.singleton(ClientMapper.class),
          Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(ClientDao.class);
        expectedClientResult = Client.builder().client_id("1").client_name("Test").client_secret("Secret").client_type("Application").status("Active").build();
        clientIds = new ArrayList<>();
    }

    @Test
    public void createClient() throws Exception {
        expectedClientResult.setClient_id("test1");
        Client client = persistenceLayer.createClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClient_id());
        assertEquals(expectedClientResult.getClient_id(), client.getClient_id());
    }

    @Test
    public void updateClient() throws Exception {
        expectedClientResult.setClient_id("test2");
        Client client = persistenceLayer.createClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClient_id());
        client.setClient_name("updated test");
        Client client1 = persistenceLayer.updateClient(client);
        assertEquals("updated test", client.getClient_name());
        client.setClient_name("Test");
    }

    @Test
    public void getClient() throws Exception {
        expectedClientResult.setClient_id("test4");
        Client client = persistenceLayer.createClient(expectedClientResult);
        clientIds.add(expectedClientResult.getClient_id());
        Client client1 = persistenceLayer.getClient(client.getClient_id());
        assertEquals(expectedClientResult.getClient_name(), client.getClient_name());
    }

    @AfterClass
    public static void after() {
        for (String clientId : clientIds) {
            persistenceLayer.delete(clientId);
        }
    }

}
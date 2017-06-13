package com.inttra.mercury.authentication.persistence;

import com.inttra.mercury.authentication.model.Client;
import com.inttra.mercury.authentication.persistence.mapper.aurora.AuthenticationMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;

import static org.junit.Assert.*;

/**
 *
 */
public class AuthenticationDaoTest {

    private static AuthenticationDao persistenceLayer;

    private static Client expectedClientResult;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
          Collections.singleton(AuthenticationMapper.class),
          Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(AuthenticationDao.class);
        expectedClientResult = Client.builder().clientId("1").clientName("Test").clientSecret("Secret").clientType("Application").status("Active").build();
    }

    @Test
    public void createClient() throws Exception {
        Client client = persistenceLayer.createClient(expectedClientResult);

        assertEquals(expectedClientResult.getClientId(), client.getClientId());
    }

    @Test
    public void updateClient() throws Exception {
    }

    @Test
    public void getAllClients() throws Exception {
    }

    @Test
    public void getClient() throws Exception {
    }

}
package com.inttra.mercury.auth.resources;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.persistence.TokenDao;
import com.inttra.mercury.auth.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import org.assertj.core.util.Strings;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.*;

import static org.junit.Assert.*;

/**
 *
 */
@Category(IntegrationTest.class)
public class AuthResourceTest {

    private static ClientResource clientResource;

    private static Client client;

    private static AuthResource authenticationResource;

    private static TokenDao tokenDao;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
          Arrays.asList(ClientMapper.class, TokenMapper.class),
          Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        clientResource = databaseRule.getInstance(ClientResource.class);
        tokenDao = databaseRule.getInstance(TokenDao.class);

        authenticationResource = databaseRule.getInstance(AuthResource.class);

        client = Client.builder().clientId("3").clientName("Test").clientSecret("Secret").clientType("Application")
              .tokenExpiryType("InactivityTimeout").tokenTtl(3600).status("Active").build();
        clientResource.addClient(client);
    }

    @Test
    public void authenticate() throws Exception {
        Token token = authenticationResource.authenticate(client.getClientId(), client.getClientSecret(), "client_credentials", "");
        assertTrue(token != null);

        if (token != null) {
            assertTrue(!Strings.isNullOrEmpty(token.getAccessToken()));
            System.out.println(token.getAccessToken());
        }
    }

    @Test
    public void validateToken() throws Exception {
        Token token = authenticationResource.authenticate(client.getClientId(), client.getClientSecret(), "client_credentials", "");
        authenticationResource.validateToken(token.getAccessToken());
    }

    @AfterClass
    public static void after() {
        clientResource.deleteClient(client.getClientId());
        tokenDao.delete(client.getClientId());
    }

}
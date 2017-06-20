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

        client = Client.builder().client_id("3").client_name("Test").client_secret("Secret").client_type("Application")
              .token_expiry_type("InactivityTimeout").token_ttl(3600).status("Active").build();
        clientResource.addClient(client);
    }

    @Test
    public void authenticate() throws Exception {
        Token token = authenticationResource.authenticate(client.getClient_id(), client.getClient_secret(), "client_credentials", "");
        assertTrue(token != null);

        if (token != null) {
            assertTrue(!Strings.isNullOrEmpty(token.getAccess_token()));
            System.out.println(token.getAccess_token());
        }
    }

    @Test
    public void validateToken() throws Exception {
        Token token = authenticationResource.authenticate(client.getClient_id(), client.getClient_secret(), "client_credentials", "");
        authenticationResource.validateToken(token.getAccess_token());
    }

    @AfterClass
    public static void after() {
        clientResource.deleteClient(client.getClient_id());
        tokenDao.delete(client.getClient_id());
    }

}
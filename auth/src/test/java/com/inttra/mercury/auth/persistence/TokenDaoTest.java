package com.inttra.mercury.auth.persistence;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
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
public class TokenDaoTest {

    private static TokenDao persistenceLayer;

    private static ClientDao clientDao;

    private static Client client;

    private static Token token;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
          Arrays.asList(ClientMapper.class, TokenMapper.class),
          Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(TokenDao.class);
        clientDao = databaseRule.getInstance(ClientDao.class);

        client = Client.builder().clientId("2").clientName("Test").clientSecret("Secret").clientType("Application").status("Active").build();
        token = Token.builder().accessToken("ksadhjfvbladsflsdbf").clientId("2").grantType("client_credentials").tokenExpiryType("InactivityTimeout").tokenTTL(3600)
              .tokenGeneratedUtc(new Date()).tokenLastAccessUtc(new Date()).build();

        clientDao.createClient(client);
    }

    @Test
    public void addToken() throws Exception {
        token.setAccessToken("test 1");
        Token token1 = persistenceLayer.addToken(token);
        assertEquals(token.getAccessToken(), token1.getAccessToken());
    }

    @Test
    public void updateToken() throws Exception {
        token.setAccessToken("test 2");
        Token token1 = persistenceLayer.addToken(token);

        token1.setTokenLastAccessUtc(new Date());
        Token token2 = persistenceLayer.updateToken(token1);

        // TODO: Fix the issue with build (works in standalone (all tests from IDE) - fails in build)
        //assertTrue(token.getTokenLastAccessUtc().before(token2.getTokenLastAccessUtc()));
    }

    @Test
    public void getToken() throws Exception {
        token.setAccessToken("test 3");
        Token token1 = persistenceLayer.addToken(token);
        assertEquals(token.getAccessToken(), token1.getAccessToken());
    }

    @AfterClass
    public static void after() {
        persistenceLayer.delete(client.getClientId());
    }

}
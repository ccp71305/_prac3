package com.inttra.mercury.auth.resources;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.persistence.ClientDao;
import com.inttra.mercury.auth.persistence.TokenDao;
import com.inttra.mercury.auth.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.auth.providers.ptui.PtuiAuthenticator;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.OKTAConfig;
import com.inttra.mercury.config.PartnerDetails;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.db.migration.ServiceName;
import org.assertj.core.util.Strings;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import javax.ws.rs.client.ClientBuilder;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 *
 */
@Category(IntegrationTest.class)
public class AuthResourceTest {

    public static final String ODEX = "odex_1";
    private static ClientResource clientResource;

    private static Client client;

    private static AuthResource authenticationResource;

    private static TokenDao tokenDao;

    private static ClientDao clientDao;

    private static PtuiAuthenticator ptuiAuthenticator;

    private static ApplicationConfiguration applicationConfiguration;

    private static OKTAConfig oktaConfig;

    private static javax.ws.rs.client.Client jerseyClient;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(ClientMapper.class, TokenMapper.class),
            Collections.emptyList(),
            ServiceName.AUTH
    );

    @BeforeClass
    public static void before() {
        clientResource = databaseRule.getInstance(ClientResource.class);
        tokenDao = databaseRule.getInstance(TokenDao.class);
        clientDao = databaseRule.getInstance(ClientDao.class);

        ptuiAuthenticator = mock(PtuiAuthenticator.class);
        applicationConfiguration = mock(ApplicationConfiguration.class);

        oktaConfig = new OKTAConfig(true, "https://dev-145175-admin.oktapreview.com", "00vL49JFpqlj1ey6uyId2QBEKWVciHDif0eivd7bsH");
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources(false, "uri", "uri", "uri", oktaConfig));
        when(applicationConfiguration.getPartnerDetails()).thenReturn(new PartnerDetails("odex", "/redirect/validate"));
        jerseyClient = ClientBuilder.newClient();
        authenticationResource = new AuthResource(applicationConfiguration, clientDao, tokenDao, ptuiAuthenticator, jerseyClient);
        client = Client.builder().clientId("3").clientName("odex").clientSecret("Secret").clientType("Application")

        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources(false, "uri", "uri", "uri"));
        when(applicationConfiguration.getPartnerDetails()).thenReturn(new PartnerDetails(ODEX, "/redirect/validate"));
        authenticationResource = new AuthResource(applicationConfiguration, clientDao, tokenDao, ptuiAuthenticator);

        client = Client.builder().clientId("3").clientName(ODEX).clientSecret("Secret").clientType("Application")
              .tokenExpiryType("InactivityTimeout").tokenTtl(3600).status("Active").build();
        clientResource.addClient(client);
    }

    @Test
    public void login() throws Exception {
        User user = authenticationResource.login("nraghul@gmail.com", "Password-1");
        assertTrue(!Strings.isNullOrEmpty(user.getSessionId()));
    }


    @Test
    public void authenticate() throws Exception {
        User user = authenticationResource.login("nraghul@gmail.com", "Password-1");
        Token token = authenticationResource.authenticate(client.getClientId(), client.getClientSecret(), "session_key", user.getSessionId());
        assertTrue(token != null);

        if (token != null) {
            assertTrue(!Strings.isNullOrEmpty(token.getAccessToken()));
            System.out.println(token.getAccessToken());
        }

        when(ptuiAuthenticator.authenticate("12345")).thenReturn(User.builder().companyId(1).companyName("Test")
              .emailAddress("a@b.com").firstName("John").surName("Doe").lastAccess("last access").checkLegalAgreement(true).loginName("Tester")
              .activityId("1").primaryPhone("1234567890").userId(1).roles(new HashSet<String>(Collections.singleton("ROLE_TEST"))).build());

        Token token2 = authenticationResource.authenticate(client.getClientId(), null, "session_key", "12345");
        assertTrue(token2 != null);
    }

    @Test
    public void validateToken() throws Exception {
        Token token = authenticationResource.authenticate(client.getClientId(), client.getClientSecret(), "client_credentials", "");
        authenticationResource.validateToken(token.getAccessToken());
    }

    @Test
    public void getUserInfo() throws Exception {
        when(ptuiAuthenticator.authenticate("12345")).thenReturn(User.builder().companyId(1).companyName("Test")
              .emailAddress("a@b.com").firstName("John").surName("Doe").lastAccess("last access").checkLegalAgreement(true).loginName("Tester")
              .activityId("1").primaryPhone("1234567890").userId(1).roles(new HashSet<String>(Collections.singleton("ROLE_TEST"))).build());

        Token token2 = authenticationResource.authenticate(client.getClientId(), null, "session_key", "12345");
        assertTrue(token2 != null);

        User user = authenticationResource.validateUser(token2.getTokenType() + " " + token2.getAccessToken());
        assertTrue(user != null);
        assertEquals("Test", user.getCompanyName());
    }

    @AfterClass
    public static void after() {
        clientResource.deleteClient(client.getClientId());
        tokenDao.delete(client.getClientId());
    }

}
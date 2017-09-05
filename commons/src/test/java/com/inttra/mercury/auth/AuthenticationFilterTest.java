package com.inttra.mercury.auth;

import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.oauth.OAuthProvider;
import com.inttra.mercury.auth.providers.ptui.PtuiAuthenticator;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.OKTAConfig;
import com.inttra.mercury.config.SecurityResources;
import org.glassfish.jersey.server.ContainerRequest;
import org.glassfish.jersey.server.internal.routing.UriRoutingContext;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

public class AuthenticationFilterTest {

    private AuthenticationFilter authenticationFilter;


    private MercuryAuthorizer mercuryAuthorizer;

    private ApplicationConfiguration applicationConfiguration;

    private OAuthProvider oAuthProvider;

    private ContainerRequest mockedRequest;

    private PtuiAuthenticator ptuiAuthenticator;

    private static OKTAConfig oktaConfig;

    @Before
    public void setup() throws URISyntaxException {
        this.mercuryAuthorizer = mock(MercuryAuthorizer.class);
        this.oAuthProvider = mock(OAuthProvider.class);
        this.applicationConfiguration = mock(ApplicationConfiguration.class);
        this.ptuiAuthenticator = mock(PtuiAuthenticator.class);
        oktaConfig = mock(OKTAConfig.class);

        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources(false, "uri", "uri", "uri", oktaConfig));
        when(applicationConfiguration.getSecurityResources().getOktaConfig()).thenReturn(new OKTAConfig(true, "https://dev-145175-admin.oktapreview.com", "00vL49JFpqlj1ey6uyId2QBEKWVciHDif0eivd7bsH"));
        this.authenticationFilter = new AuthenticationFilter(mercuryAuthorizer, oAuthProvider, ptuiAuthenticator);

        this.mockedRequest = mock(ContainerRequest.class);

        UriRoutingContext mockedUriRoutingContext = mock(UriRoutingContext.class);
        URI mockedUri = new URI("/somepath");
        when(mockedUriRoutingContext.getRequestUri()).thenReturn(mockedUri);
        when(mockedRequest.getUriInfo()).thenReturn(mockedUriRoutingContext);
        when(mockedRequest.getMethod()).thenReturn("GET");
        when(mockedRequest.getHeaderString("Authorization")).thenReturn("Bearer TestToken");
    }

    @Test
    public void testFilterNoToken() throws Exception {
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources(false, "uri", "uri", "uri", oktaConfig));
        when(mockedRequest.getHeaderString("Authorization")).thenReturn("Bearer ");
        when(mockedRequest.getMethod()).thenReturn("GET");

        boolean exceptionHappens = false;
        try {
            authenticationFilter.filter(mockedRequest);
        } catch (WebApplicationException e) {
            exceptionHappens = true;
        }
        assertTrue (exceptionHappens);
    }

    @Test
    public void testFilter() throws Exception {
        Token token = Token.builder().accessToken("ksadhjfvbladsflsdbf").clientId("2").grantType("client_credentials").tokenExpiryType("InactivityTimeout").tokenTtl( 3600)
              .tokenGeneratedUtc(new Date()).tokenLastAccessUtc(new Date()).build();

        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources(true, "uri", "uri", "uri", oktaConfig));
        when(oAuthProvider.getToken("TestToken")).thenReturn(token);
        when(oAuthProvider.getUserInfo("TestToken")).thenReturn(User.builder().companyId(1).companyName("Test")
              .emailAddress("a@b.com").firstName("John").surName("Doe").lastAccess("last access").checkLegalAgreement(true).loginName("Tester")
              .activityId("1").primaryPhone("1234567890").userId(1).roles(new HashSet<String>(Collections.singleton("ROLE_TEST"))).build());
        when(oAuthProvider.isTokenValid(token)).thenReturn(true);
        authenticationFilter.filter(mockedRequest);
    }

}
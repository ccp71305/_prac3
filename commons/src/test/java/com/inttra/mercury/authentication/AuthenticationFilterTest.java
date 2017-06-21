package com.inttra.mercury.authentication;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.SecurityResources;
import org.glassfish.jersey.server.ContainerRequest;
import org.glassfish.jersey.server.internal.routing.UriRoutingContext;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Cookie;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;

public class AuthenticationFilterTest {

    private AuthenticationFilter authenticationFilter;

    private PtuiAuthenticator ptuiAuthenticator;

    private PtuiAuthorizer ptuiAuthorizer;

    private ApplicationConfiguration applicationConfiguration;

    private OAuthProvider oAuthProvider;

    private ContainerRequest mockedRequest;

    @Before
    public void setup() throws URISyntaxException {
        this.ptuiAuthenticator = mock(PtuiAuthenticator.class);
        this.ptuiAuthorizer = mock(PtuiAuthorizer.class);
        this.applicationConfiguration = mock(ApplicationConfiguration.class);
        this.oAuthProvider = mock(OAuthProvider.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources(false, "uri"));
        this.authenticationFilter = new AuthenticationFilter(ptuiAuthenticator, ptuiAuthorizer, oAuthProvider, applicationConfiguration);

        this.mockedRequest = mock(ContainerRequest.class);
        Map<String, Cookie> cookies = new HashMap<>();
        cookies.put("SESSION_KEY", new Cookie("SESSION_KEY", "jfdksafjd;lsaf"));
        when(mockedRequest.getCookies()).thenReturn(cookies);

        UriRoutingContext mockedUriRoutingContext = mock(UriRoutingContext.class);
        URI mockedUri = new URI("/somepath");
        when(mockedUriRoutingContext.getRequestUri()).thenReturn(mockedUri);
        when(mockedRequest.getUriInfo()).thenReturn(mockedUriRoutingContext);
    }

    @Test
    public void filterNoCookie() throws Exception {
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources(false, "uri"));
        when(mockedRequest.getCookies()).thenReturn(new HashMap<>());
        boolean exceptionHappens = false;
        try {
            authenticationFilter.filter(mockedRequest);
        } catch (WebApplicationException e) {
            exceptionHappens = true;
        }
        assert (exceptionHappens == false);

    }

    @Test
    public void filterMocked() throws Exception {
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources(true, "uri"));
        authenticationFilter.filter(mockedRequest);

    }

    @Test
    public void filterAuthorized() throws Exception {
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources(false, "uri"));
        authenticationFilter.filter(mockedRequest);
        verify(mockedRequest, times(1)).setSecurityContext(any());
    }

}
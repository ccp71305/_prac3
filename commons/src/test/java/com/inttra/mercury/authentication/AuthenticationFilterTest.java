package com.inttra.mercury.authentication;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.SecurityResources;
import org.glassfish.jersey.server.ContainerRequest;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Cookie;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;

public class AuthenticationFilterTest {

    private AuthenticationFilter authenticationFilter;

    private PtuiAuthenticator ptuiAuthenticator;

    private PtuiAuthorizer ptuiAuthorizer;

    private ApplicationConfiguration applicationConfiguration;

    private ContainerRequest mockedRequest;

    @Before
    public void setup() {
        this.ptuiAuthenticator = mock(PtuiAuthenticator.class);
        this.ptuiAuthorizer = mock(PtuiAuthorizer.class);
        this.applicationConfiguration = mock(ApplicationConfiguration.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources(false, "uri"));
        this.authenticationFilter = new AuthenticationFilter(ptuiAuthenticator, ptuiAuthorizer, applicationConfiguration);

        this.mockedRequest = mock(ContainerRequest.class);
        Map<String, Cookie> cookies = new HashMap<>();
        cookies.put("SESSION_KEY", new Cookie("SESSION_KEY", "jfdksafjd;lsaf"));
        when(mockedRequest.getCookies()).thenReturn(cookies);
    }

    @Test
    public void filterNoCookie() throws Exception {
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources(false, "uri"));
        ContainerRequest mockedRequest = mock(ContainerRequest.class);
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
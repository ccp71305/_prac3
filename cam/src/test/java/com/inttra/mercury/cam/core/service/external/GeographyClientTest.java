package com.inttra.mercury.cam.core.service.external;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.cam.core.model.Location;
import com.inttra.mercury.cam.core.model.LocationFunction;
import com.inttra.mercury.cam.core.model.LocationIdentifier;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rest.ServiceLocator;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class GeographyClientTest {

    private static final String GEOGRAPHY_PATH = "/some/path";
    private static final Integer LOCATION_ID = 12345;
    private static final String CLIENT_ID = "clientId";
    private static final String TOKEN_TYPE = "Bearer";
    
    @Mock
    private Client client;

    @Mock
    private ServiceLocator serviceLocator;

    @Mock
    private AuthClient authClient;

    @Mock
    private Invocation.Builder invocation;

    private GeographyClient geographyClient;

    @Before
    public void setUp() throws Exception {
        initJerseyMocks();
        final ServiceDefinition service = new ServiceDefinition("geography", GEOGRAPHY_PATH);
        given(serviceLocator.findService(any())).willReturn(Optional.of(service));
        geographyClient = new GeographyClient(client, serviceLocator, authClient);

        given(authClient.getToken()).willReturn(createToken());
    }

    private Token createToken() {
        final Token token = new Token();
        token.setClientId(CLIENT_ID);
        token.setTokenType(TOKEN_TYPE);
        return token;
    }

    @Test
    public void getLocationById_shouldReturnEmptyOptional_whenLocationNotFound() {
        // given
        given(invocation.get(Location.class)).willReturn(null);

        // when
        final Optional<Location> locationOpt = geographyClient.getLocationById(LOCATION_ID);

        // then
        assertThat(locationOpt.isPresent()).isFalse();
    }

    @Test
    public void getLocationById_shouldReturnEmptyOptional_whenErrorOccurred() {
        // given
        given(invocation.get(Location.class)).willThrow(NullPointerException.class);

        // when
        final Optional<Location> locationOpt = geographyClient.getLocationById(LOCATION_ID);

        // then
        assertThat(locationOpt.isPresent()).isFalse();
    }

    @Test
    public void getLocationById_shouldReturnNonEmptyOptional_whenLocationFound() {
        // given
        final Location location = createLocation();
        given(invocation.get(Location.class)).willReturn(location);


        // when
        final Optional<Location> locationOpt = geographyClient.getLocationById(LOCATION_ID);

        // then
        assertThat(locationOpt.isPresent()).isTrue();
        assertThat(locationOpt.get()).isEqualTo(location);
    }

    private Location createLocation() {
        return Location.builder()
                .id(LOCATION_ID)
                .identifiers(ImmutableList.of(LocationIdentifier.builder().type("UNLOCODE").value("XXX").build()))
                .functions(ImmutableList.of(LocationFunction.builder().functionCode("port").build()))
                .build();
    }

    private void initJerseyMocks() {
        final WebTarget webTarget = mock(WebTarget.class);
        given(client.target(anyString())).willReturn(webTarget);
        given(webTarget.resolveTemplate(anyString(), any())).will(InvocationOnMock::getMock);
        given(webTarget.request(ArgumentMatchers.<MediaType>any())).willReturn(invocation);
        given(invocation.header(any(), any())).will(InvocationOnMock::getMock);
    }
    
}
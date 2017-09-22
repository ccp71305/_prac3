package com.inttra.mercury.connections.resource;

import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.service.ConnectionSearchService;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.apache.commons.io.IOUtils;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class ConnectionsResourceEndpointTest {

    private final ConnectionSearchService connectionSearchServiceMock = mock(ConnectionSearchService.class);

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .addResource(new ConnectionsResource(connectionSearchServiceMock, null, null))
            .build();

    @Before
    public void setUp() throws Exception {
        given(connectionSearchServiceMock.search(eq(ConnectionType.CARRIER), anyString(), anyInt(), anyBoolean(), anyString()))
                .willReturn(Collections.singletonList(mock(Connection.class)));
    }

    @Test
    public void shouldShowBadRequestForUnknownConnectionType() throws Exception {
        //given
        Invocation.Builder request = resources.client().target("/connections?type=wrongtype")
                .request();
        // when
        Response response = request.get();

        // then
        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(readResponseBody(response)).contains("query param type must be one of [CUSTOMER, CARRIER]");
    }

    @Test
    public void shouldNotAllowNullConnectionType() throws Exception {
        //given
        Invocation.Builder request = resources.client().target("/connections")
                .request();
        // when
        Response response = request.get();

        // then
        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(readResponseBody(response)).contains("query param type may not be null");
    }

    private String readResponseBody(Response response) throws IOException {
        return IOUtils.readLines((InputStream) response.getEntity()).stream().collect(Collectors.joining());
    }
}

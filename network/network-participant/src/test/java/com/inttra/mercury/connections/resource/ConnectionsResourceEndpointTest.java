package com.inttra.mercury.connections.resource;

import io.dropwizard.testing.junit.ResourceTestRule;
import org.apache.commons.io.IOUtils;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.io.InputStream;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class ConnectionsResourceEndpointTest {

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .addResource(new ConnectionsResource(null, null, null, null, null))
            .build();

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
        assertThat(readResponseBody(response)).contains("query param type must not be null");
    }

    private String readResponseBody(Response response) throws IOException {
        return IOUtils.readLines((InputStream) response.getEntity()).stream().collect(Collectors.joining());
    }
}

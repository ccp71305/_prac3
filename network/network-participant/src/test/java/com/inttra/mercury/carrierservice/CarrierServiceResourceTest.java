package com.inttra.mercury.carrierservice;

import com.inttra.mercury.carrierservice.persistence.CarrierServiceDao;
import com.inttra.mercury.carrierservice.resources.CarrierServiceResource;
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
import static org.mockito.Mockito.mock;

public class CarrierServiceResourceTest {
    private final CarrierServiceDao carrierServiceDao = mock(CarrierServiceDao.class);

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .addResource(new CarrierServiceResource(carrierServiceDao))
            .build();

    @Test
    public void shouldAcceptOptionallyTradeLane() throws IOException {
        //given
        Invocation.Builder request = resources.client().target("/carrier/service?participantid=120")
                .request();
        // when
        Response response = request.get();

        //then
        // then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(readResponseBody(response)).contains("[]");
    }

    @Test
    public void shouldAcceptValidTradeLaneParameter() throws IOException {
        //given
        Invocation.Builder request = resources.client().target("/carrier/service?participantid=120&tradelane=AS-AS")
                .request();
        // when
        Response response = request.get();

        //then
        // then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(readResponseBody(response)).contains("[]");
    }

    @Test
    public void shouldValidateTradeLaneParameter() throws IOException {
        //given
        Invocation.Builder request = resources.client().target("/carrier/service?participantid=120&tradelane=AF-XT")
                .request();
        // when
        Response response = request.get();

        //then
        // then
        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(readResponseBody(response)).contains("{\"errors\":[\"query param tradelane is invalid, should consist of 2 continent codes separated by dash: AF-EU\"]}");
    }

    @Test
    public void shouldReturnPortsByService() throws IOException {
        //given
        Invocation.Builder request = resources.client().target("/carrier/service/150/ports?polByTradeLane=AS-AS")
                .request();
        // when
        Response response = request.get();

        //then
        // then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(readResponseBody(response)).contains("[]");
    }


    private String readResponseBody(Response response) throws IOException {
        return IOUtils.readLines((InputStream) response.getEntity()).stream().collect(Collectors.joining());
    }
}

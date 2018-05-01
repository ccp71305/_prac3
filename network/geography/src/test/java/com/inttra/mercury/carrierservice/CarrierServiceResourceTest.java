package com.inttra.mercury.carrierservice;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceDao;
import com.inttra.mercury.carrierservice.resources.CarrierServiceResource;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.persistence.GeographyDao;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.apache.commons.io.IOUtils;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.Mockito;

import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class CarrierServiceResourceTest {
    private final CarrierServiceDao carrierServiceDao = mock(CarrierServiceDao.class);
    private final GeographyDao geographyDao = mock(GeographyDao.class);

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .addResource(new CarrierServiceResource(carrierServiceDao, geographyDao))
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
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(readResponseBody(response)).contains("[]");
    }

    @Test
    public void shouldReturnServicesByName() throws IOException {
        //given
        final Invocation.Builder request = resources
                .client()
                .target("/carrier/service?participantid=120&name=RANDOM")
                .request();

        //when
        Response response = request.get();

        //then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(readResponseBody(response)).contains("[]");
    }

    @Test
    public void shouldReturnServicesByPorts() throws IOException {
        //given
        final Invocation.Builder request = resources
                .client()
                .target("/carrier/service?participantid=120&load=24522&discharge=22339")
                .request();

        //when
        Response response = request.get();

        //then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(readResponseBody(response)).contains("[]");
    }

    @Test
    public void shouldReturnServicesByPortsOfEquivalence() throws IOException {
        //given
        final int portOfLoad = 24522;
        final int portOfEq = 24533;
        final int portOfDischarge = 22339;
        given(geographyDao.getById(portOfLoad)).willReturn(Optional.of(
                Geography.builder()
                        .locationId(portOfLoad)
                        .portsOfEquivalence(ImmutableList.of(Geography.builder()
                                .locationId(portOfEq)
                                .build()))
                        .build()));
        final Invocation.Builder request = resources
                .client()
                .target("/carrier/service?participantid=120&load=" + portOfLoad + "&discharge=" + portOfDischarge)
                .request();

        //when
        Response response = request.get();

        //then
        verify(geographyDao).getById(portOfLoad);
        verify(geographyDao).getById(portOfDischarge);
        verify(carrierServiceDao).getCarrierServicesByPorts(eq(ImmutableSet.of(portOfLoad, portOfEq)), eq(ImmutableSet.of(portOfDischarge)), eq(120));
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(readResponseBody(response)).contains("[]");
    }

    @Test
    public void shouldFailOnTradelaneParameterWithExtras() throws IOException {
        //given
        final Invocation.Builder request = resources
                .client()
                .target("/carrier/service?participantid=120&tradelane=AS-AS&load=2555")
                .request();

        //when
        Response response = request.get();

        //then
        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(readResponseBody(response)).contains("tradelane cannot be used with name, load, discharge");
    }

    @Test
    public void shouldFailOnNameParameterWithExtras() throws IOException {
        //given
        final Invocation.Builder request = resources
                .client()
                .target("/carrier/service?participantid=120&name=AS-AS&load=2555")
                .request();

        //when
        Response response = request.get();

        //then
        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(readResponseBody(response)).contains("name cannot be used with tradelane, load, discharge");
    }

    @Test
    public void shouldFailOnLoadParameterWithoutDischarge() throws IOException {
        //given
        final Invocation.Builder request = resources
                .client()
                .target("/carrier/service?participantid=120&load=14525")
                .request();

        //when
        Response response = request.get();

        //then
        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(readResponseBody(response)).contains("load cannot be used without discharge");
    }

    @Test
    public void shouldFailOnDischargeParameterWithoutLoad() throws IOException {
        //given
        final Invocation.Builder request = resources
                .client()
                .target("/carrier/service?participantid=120&discharge=14525")
                .request();

        //when
        Response response = request.get();

        //then
        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(readResponseBody(response)).contains("discharge cannot be used without load");
    }

    private String readResponseBody(Response response) throws IOException {
        return IOUtils.readLines((InputStream) response.getEntity()).stream().collect(Collectors.joining());
    }
}

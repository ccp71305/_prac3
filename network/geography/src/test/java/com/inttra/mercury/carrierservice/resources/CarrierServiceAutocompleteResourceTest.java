package com.inttra.mercury.carrierservice.resources;

import com.inttra.mercury.carrierservice.model.CarrierServiceAutocomplete;
import com.inttra.mercury.carrierservice.services.CarrierServiceAutocompleteService;
import com.inttra.mercury.geography.model.Continent;
import io.dropwizard.testing.junit.ResourceTestRule;
import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.core.Response;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static com.inttra.mercury.util.JsonSupport.toJson;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class CarrierServiceAutocompleteResourceTest {

    private final CarrierServiceAutocompleteService carrierServiceAutocompleteService =
            mock(CarrierServiceAutocompleteService.class);

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .addResource(new CarrierServiceAutocompleteResource(carrierServiceAutocompleteService))
            .build();

    @Test
    public void shouldReturnCarrierServicesWithTradeLanes() {
        //given
        final List<CarrierServiceAutocomplete> carrierServices = Collections.singletonList(
                CarrierServiceAutocomplete.builder()
                        .serviceId(123)
                        .serviceName("WestBound")
                        .carrierId(456)
                        .squashedTradeLane(Arrays.asList(Continent.EU, Continent.NA))
                        .build());
        given(carrierServiceAutocompleteService.getCarrierServiceAutocompletes()).willReturn(carrierServices);

        //when
        final Response response = resources.client()
                .target("/carrier/service-autocomplete")
                .request()
                .get();

        //then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(readResponseBody(response)).isEqualTo(toJson(carrierServices));
    }

    @SneakyThrows
    private String readResponseBody(Response response) {
        return IOUtils.readLines((InputStream) response.getEntity()).stream().collect(Collectors.joining());
    }
}

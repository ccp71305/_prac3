package com.inttra.mercury.carrierservice.resources;

import com.inttra.mercury.carrierservice.model.CarrierServiceAutocomplete;
import com.inttra.mercury.carrierservice.services.CarrierServiceAutocompleteService;
import com.inttra.mercury.geography.model.Continent;
import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class CarrierServiceAutocompleteResourceTest {

    private final CarrierServiceAutocompleteService carrierServiceAutocompleteService =
            mock(CarrierServiceAutocompleteService.class);

    private CarrierServiceAutocompleteResource resource = new CarrierServiceAutocompleteResource(carrierServiceAutocompleteService);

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

        List<CarrierServiceAutocomplete> results =  resource.getCarrierServiceAutocompletes();
        Assert.assertNotNull(results);
        Assert.assertEquals(results, carrierServices);
    }
}

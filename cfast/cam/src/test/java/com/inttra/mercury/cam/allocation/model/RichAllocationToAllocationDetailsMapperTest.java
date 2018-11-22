package com.inttra.mercury.cam.allocation.model;

import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class RichAllocationToAllocationDetailsMapperTest {
    @Mock
    private CachingContainerTypeService cachingContainerTypeService;
    @Mock
    private CustomerService customerService;
    @InjectMocks
    private RichAllocationToAllocationDetailsMapper mapper;

    @Test
    public void shouldMapRichAllocation() {
        //given
        Allocation allocation = Allocation.builder().build();
        Forecast forecast = Forecast.builder()
                .uniqueId("forecastId")
                .details(ForecastDetails.builder()
                        .containerType("22G0")
                        .customerKey("customerKey")
                        .build())
                .build();
        Supply supply = Supply.builder()
                .uniqueId("supplyId")
                .details(SupplyDetails.builder()
                        .supplyBy(SupplyBy.PORT)
                        .build())
                .build();
        RichAllocation richAllocation = new RichAllocation(allocation, forecast, supply);

        //when
        AllocationDetails allocationDetails = mapper.apply(richAllocation);

        //then
        assertThat(allocationDetails.getForecastId()).isEqualTo(forecast.getUniqueId());
        assertThat(allocationDetails.getSupplyId()).isEqualTo(supply.getUniqueId());
    }

    @Test
    public void shouldMapRichAllocationWithCustomer() {
        //given
        Customer customer = Customer.builder()
                .customerKey("customerKey")
                .alias("customerAlias")
                .name("customerName")
                .build();
        given(customerService.getByKey("customerKey")).willReturn(Optional.of(customer));

        Allocation allocation = Allocation.builder().build();
        Forecast forecast = Forecast.builder()
                .uniqueId("forecastId")
                .details(ForecastDetails.builder()
                        .containerType("22G0")
                        .customerKey("customerKey")
                        .build())
                .build();
        Supply supply = Supply.builder()
                .uniqueId("supplyId")
                .details(SupplyDetails.builder()
                        .supplyBy(SupplyBy.PORT)
                        .build())
                .build();
        RichAllocation richAllocation = new RichAllocation(allocation, forecast, supply);

        //when
        AllocationDetails allocationDetails = mapper.apply(richAllocation);

        //then
        assertThat(allocationDetails.getForecastId()).isEqualTo(forecast.getUniqueId());
        assertThat(allocationDetails.getSupplyId()).isEqualTo(supply.getUniqueId());
        assertThat(allocationDetails.getCustomerKey()).isEqualTo(customer.getCustomerKey());
        assertThat(allocationDetails.getCustomerName()).isEqualTo(customer.getName());
        assertThat(allocationDetails.getCustomerAlias()).isEqualTo(customer.getAlias());
    }
}

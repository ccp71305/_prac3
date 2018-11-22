package com.inttra.mercury.cam.dashboards.supply;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.contract.model.AllocationBooking;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.customer.model.CustomerUnit;
import com.inttra.mercury.cam.dashboards.supply.model.Booked;
import com.inttra.mercury.cam.dashboards.supply.model.ExpansionRow;
import com.inttra.mercury.cam.forecast.api.ForecastFinder;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class ForecastExpansionRowsResolverTest {
    private ForecastFinder forecastService;
    private ForecastExpansionRowsResolver forecastExpansionRowsResolver;

    @Before
    public void setUp() {
        forecastService = mock(ForecastFinder.class);
        forecastExpansionRowsResolver = new ForecastExpansionRowsResolver(forecastService);
    }

    @Test
    public void shouldReturnEmptyExpansionRows() {
        //given
        TenantContext tenantContext = mock(TenantContext.class);

        //when
        List<ExpansionRow> expansionRows = forecastExpansionRowsResolver.getExpansionRows(tenantContext, Collections.emptyList());

        //then
        assertThat(expansionRows).isEmpty();
    }


    @Test
    public void shouldReturnExpansionRows() {
        //given
        TenantContext tenantContext = mock(TenantContext.class);

        Forecast forecast = createForecast();
        given(forecastService.findBatch(eq(tenantContext), anyList()))
                .willReturn(ImmutableList.of(forecast));

        //when
        List<ExpansionRow> expansionRows = forecastExpansionRowsResolver.getExpansionRows(tenantContext, Collections.singletonList(getSupply()));

        //then
        assertThat(expansionRows).containsExactly(ExpansionRow.builder()
                .derivedFrom(ExpansionRow.DerivedFrom.FORECAST)
                .forecastId("abc")
                .supplyId("zzz")
                .allocationId("allocId")
                .customer(CustomerUnit.builder()
                        .customerKey("xyz")
                        .name("Consignee")
                        .alias("XYZ")
                        .build())
                .portOfLoad(Seaport.builder()
                        .locationId(1000)
                        .locationName("NJ")
                        .build())
                .portOfDischarge(Seaport.builder()
                        .locationId(1001)
                        .locationName("NY")
                        .build())
                .fulfilledTeu(10.0f)
                .bookedTeu(5)
                .bookings(Collections.singletonList(Booked.builder()
                        .teu(5)
                        .ffRef("ffRef")
                        .build()))
                .supplyBy(SupplyBy.SERVICE)
                .build());
    }

    private Forecast createForecast() {
        return Forecast.builder()
                .uniqueId("abc")
                .details(ForecastDetails.builder()
                        .customerKey("xyz")
                        .customerName("Consignee")
                        .customerAlias("XYZ")
                        .portOfLoad(Seaport.builder()
                                .locationId(1000)
                                .locationName("NJ")
                                .build())
                        .portOfDischarge(Seaport.builder()
                                .locationId(1001)
                                .locationName("NY")
                                .build())
                        .build())
                .build();
    }

    private Supply getSupply() {
        return Supply.builder()
                .uniqueId("zzz")
                .allocations(Collections.singletonList(Allocation.builder()
                        .forecastId("abc")
                        .quantity(10)
                        .allocationId("allocId")
                        .supplyId("zzz")
                        .bookings(Collections.singletonList(AllocationBooking.builder()
                                .bookedTeu(5)
                                .fFReferenceNumber("ffRef")
                                .build()))
                        .build()))
                .details(SupplyDetails.builder()
                        .supplyBy(SupplyBy.SERVICE)
                        .build())
                .build();
    }
}
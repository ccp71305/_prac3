package com.inttra.mercury.cam.dashboards.supply;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.contract.model.AllocationBooking;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.customer.model.CustomerUnit;
import com.inttra.mercury.cam.dashboards.supply.model.Booked;
import com.inttra.mercury.cam.dashboards.supply.model.ExpansionRow;
import com.inttra.mercury.cam.dashboards.supply.model.SupplyDashboardExpansion;
import com.inttra.mercury.cam.supply.api.SupplyFinder;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBooking;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class SupplyDashboardExpansionServiceTest {
    private static final YearAndWeek YEAR_AND_WEEK = YearAndWeek.valueOf(201833);
    private static final int SERVICE_ID = 317;
    private SupplyFinder supplyService;
    private BookingNoticesExpansionRowsResolver bookingNoticesExpansionRowsResolver;
    private ForecastExpansionRowsResolver forecastExpansionRowsResolver;
    private PortsOfEquivalenceEnricher portsOfEquivalenceEnricher;
    private SupplyDashboardExpansionService supplyDashboardExpansionService;

    @Before
    public void setUp() {
        supplyService = mock(SupplyFinder.class);
        bookingNoticesExpansionRowsResolver = mock(BookingNoticesExpansionRowsResolver.class);
        forecastExpansionRowsResolver = mock(ForecastExpansionRowsResolver.class);
        portsOfEquivalenceEnricher = mock(PortsOfEquivalenceEnricher.class);
        supplyDashboardExpansionService = new SupplyDashboardExpansionService(
                supplyService,
                bookingNoticesExpansionRowsResolver,
                forecastExpansionRowsResolver,
                portsOfEquivalenceEnricher
        );
    }

    @Test
    public void getEmptyExpansion() {
        //given
        TenantContext tenantContext = mock(TenantContext.class);

        //when
        SupplyDashboardExpansion expansion = supplyDashboardExpansionService.getExpansion(tenantContext, YEAR_AND_WEEK,
                new SupplyDashboardFilter("AS-AF", RateType.FAK, SERVICE_ID));

        //then
        assertThat(expansion).isNotNull();
        assertThat(expansion.getExpansionRows()).isNotNull().isEmpty();
    }

    @Test
    public void getExpansion() {
        //given
        TenantContext tenantContext = mock(TenantContext.class);
        ImmutableList<Supply> supplies = ImmutableList.of(createSupply());
        given(supplyService.findRange(tenantContext, YEAR_AND_WEEK, YEAR_AND_WEEK)).willReturn(supplies);
        given(forecastExpansionRowsResolver.getExpansionRows(tenantContext, supplies))
                .willReturn(ImmutableList.of(createForecastExpansionRow()));
        given(bookingNoticesExpansionRowsResolver.getExpansionRows(tenantContext, supplies))
                .willReturn(ImmutableList.of(createBookingExpansionRow()));

        //when
        SupplyDashboardExpansion expansion = supplyDashboardExpansionService.getExpansion(tenantContext, YearAndWeek.valueOf(201833),
                new SupplyDashboardFilter("AS-AF", RateType.FAK, SERVICE_ID));

        //then
        assertThat(expansion).isNotNull();
        assertThat(expansion.getExpansionRows()).containsExactly(
                createForecastExpansionRow(),
                createBookingExpansionRow()
        );
        verify(portsOfEquivalenceEnricher).enrich(ImmutableList.of(
                createForecastExpansionRow(),
                createBookingExpansionRow()
        ));
    }

    private ExpansionRow createForecastExpansionRow() {
        return ExpansionRow.builder()
                .derivedFrom(ExpansionRow.DerivedFrom.FORECAST)
                .forecastId("forecastId")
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
                .build();
    }

    private ExpansionRow createBookingExpansionRow() {
        return ExpansionRow.builder()
                .derivedFrom(ExpansionRow.DerivedFrom.BOOKING)
                .bookingRequestId("bnId")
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
                .bookedTeu(10)
                .bookings(Collections.singletonList(Booked.builder()
                        .teu(10)
                        .ffRef("ffRef")
                        .build()))
                .supplyBy(SupplyBy.SERVICE)
                .build();
    }

    private Supply createSupply() {
        return Supply.builder()
                .rateType(RateType.FAK)
                .bookings(Collections.singletonList(SupplyBooking.builder()
                        .bookingRequestId("bnId")
                        .bookedTeu(10)
                        .fFReferenceNumber("ffRef")
                        .build()))
                .details(SupplyDetails.builder()
                        .tradeLane("AS-AF")
                        .serviceId(SERVICE_ID)
                        .supplyBy(SupplyBy.SERVICE)
                        .build())
                .allocations(Collections.singletonList(Allocation.builder()
                        .forecastId("forecastId")
                        .quantity(10)
                        .allocationId("allocId")
                        .supplyId("zzz")
                        .bookings(Collections.singletonList(AllocationBooking.builder()
                                .bookedTeu(5)
                                .fFReferenceNumber("ffRef")
                                .build()))
                        .build()))
                .build();
    }
}
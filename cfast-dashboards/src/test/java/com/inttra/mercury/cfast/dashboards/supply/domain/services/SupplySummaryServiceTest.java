package com.inttra.mercury.cfast.dashboards.supply.domain.services;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.cfast.dashboards.config.Bindings;
import com.inttra.mercury.cfast.dashboards.config.CarrierDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.config.CustomerDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.core.tenant.TenantContext;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.supply.domain.filters.SupplySummaryFilter;
import com.inttra.mercury.cfast.dashboards.supply.domain.model.SupplySummary;
import com.inttra.mercury.cfast.dashboards.supply.domain.model.SupplySummaryDashboard;
import com.inttra.mercury.cfast.ddbmodel.RateType;
import org.junit.Before;
import org.junit.Test;

import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class SupplySummaryServiceTest {
    private static final int YEAR_WEEK_1 = 201801;
    private static final int YEAR_WEEK_2 = 201802;
    private static final String TRADE_LANE_EU_NA = "EU-NA";
    private static final String TRADE_LANE_EU_AS = "EU-AS";
    private static final int TENANT_1 = 123;
    private static final int TENANT_2 = 124;
    private static final int CARRIER_1 = 456;
    private static final int CARRIER_2 = 457;
    private static final int CARRIER_3 = 458;
    private static final int QUANTITY = 10;

    @Inject
    @Bindings.SemiAggrSupplyStore
    private Store<String, LightSupply> supplyStore;

    @Inject
    private SupplySummaryService supplySummaryService;

    @Before
    public void setUp() {
        Injector injector = Guice.createInjector(new CustomerDashboardStoreModule(), new CarrierDashboardStoreModule());
        injector.injectMembers(this);
    }

    @Test
    public void shouldFilterByTenant() {
        //given
        LightSupply supply1 = lightSupplyBuilder().globalParticipantId(TENANT_1).build();
        LightSupply supply2 = lightSupplyBuilder().globalParticipantId(TENANT_2).build();
        Stream.of(supply1, supply2).forEach(supplyStore::putItem);

        //when
        SupplySummaryDashboard supplySummaryDashboard = supplySummaryService.supplySummaryDashboard(tenantContextFrom(TENANT_1),
                new SupplySummaryFilter(YEAR_WEEK_1, TRADE_LANE_EU_NA, RateType.FAK));

        //then
        assertThat(supplySummaryDashboard).isNotNull();
        assertThat(supplySummaryDashboard.getSupplySummaries())
                .containsExactlyInAnyOrder(
                        supplySummaryBuilder().build()
                );
    }

    @Test
    public void shouldFilterByYearWeek() {
        //given
        LightSupply supply1 = lightSupplyBuilder().yearAndWeek(YEAR_WEEK_1).build();
        LightSupply supply2 = lightSupplyBuilder().yearAndWeek(YEAR_WEEK_2).build();
        Stream.of(supply1, supply2).forEach(supplyStore::putItem);

        //when
        SupplySummaryDashboard supplySummaryDashboard = supplySummaryService.supplySummaryDashboard(tenantContextFrom(TENANT_1),
                new SupplySummaryFilter(YEAR_WEEK_1, TRADE_LANE_EU_NA, RateType.FAK));

        //then
        assertThat(supplySummaryDashboard).isNotNull();
        assertThat(supplySummaryDashboard.getSupplySummaries())
                .containsExactly(
                        supplySummaryBuilder().build()
                );
    }

    @Test
    public void shouldFilterByTradeLane() {
        //given
        LightSupply supply1 = lightSupplyBuilder().tradeLane(TRADE_LANE_EU_NA).build();
        LightSupply supply2 = lightSupplyBuilder().tradeLane(TRADE_LANE_EU_AS).build();
        Stream.of(supply1, supply2).forEach(supplyStore::putItem);

        //when
        SupplySummaryDashboard supplySummaryDashboard = supplySummaryService.supplySummaryDashboard(tenantContextFrom(TENANT_1),
                new SupplySummaryFilter(YEAR_WEEK_1, TRADE_LANE_EU_NA, RateType.FAK));

        //then
        assertThat(supplySummaryDashboard).isNotNull();
        assertThat(supplySummaryDashboard.getSupplySummaries())
                .containsExactly(
                        supplySummaryBuilder().build()
                );
    }

    @Test
    public void shouldFilterByRateType() {
        //given
        LightSupply supply1 = lightSupplyBuilder().rateType(RateType.FAK).build();
        LightSupply supply2 = lightSupplyBuilder().rateType(RateType.NAC).build();
        Stream.of(supply1, supply2).forEach(supplyStore::putItem);

        //when
        SupplySummaryDashboard supplySummaryDashboard = supplySummaryService.supplySummaryDashboard(tenantContextFrom(TENANT_1),
                new SupplySummaryFilter(YEAR_WEEK_1, TRADE_LANE_EU_NA, RateType.FAK));

        //then
        assertThat(supplySummaryDashboard).isNotNull();
        assertThat(supplySummaryDashboard.getSupplySummaries())
                .containsExactly(
                        supplySummaryBuilder().build()
                );
    }

    @Test
    public void shouldAggregateByCarrier() {
        //given
        LightSupply supply1 = lightSupplyBuilder().carrierParticipantId(CARRIER_1)
                .allocatedQty(4)
                .qty(6)
                .build();
        LightSupply supply2 = lightSupplyBuilder().carrierParticipantId(CARRIER_1)
                .supplyBookedQty(2)
                .allocationBookedQty(1)
                .build();
        LightSupply supply3 = lightSupplyBuilder().carrierParticipantId(CARRIER_2).build();
        Stream.of(supply1, supply2, supply3).forEach(supplyStore::putItem);

        //when
        SupplySummaryDashboard supplySummaryDashboard = supplySummaryService.supplySummaryDashboard(tenantContextFrom(TENANT_1),
                new SupplySummaryFilter(YEAR_WEEK_1, TRADE_LANE_EU_NA, RateType.FAK));

        //then
        assertThat(supplySummaryDashboard).isNotNull();
        assertThat(supplySummaryDashboard.getSupplySummaries())
                .containsExactlyInAnyOrder(
                        supplySummaryBuilder()
                                .carrierId(CARRIER_1)
                                .totalSupply(16)
                                .allocatedQty(14)
                                .allocatedPercentage(88)
                                .bookedQty(13)
                                .bookedPercentage(81)
                                .build(),
                        supplySummaryBuilder()
                                .carrierId(CARRIER_2)
                                .build()
                );
    }

    @Test
    public void shouldSortByTotalSupply() {
        //given
        LightSupply supply1 = lightSupplyBuilder().carrierParticipantId(CARRIER_1).qty(100).build();
        LightSupply supply2 = lightSupplyBuilder().carrierParticipantId(CARRIER_2).qty(200).build();
        LightSupply supply3 = lightSupplyBuilder().carrierParticipantId(CARRIER_3).qty(50).build();
        Stream.of(supply1, supply2, supply3).forEach(supplyStore::putItem);

        //when
        SupplySummaryDashboard supplySummaryDashboard = supplySummaryService.supplySummaryDashboard(tenantContextFrom(TENANT_1),
                new SupplySummaryFilter(YEAR_WEEK_1, TRADE_LANE_EU_NA, RateType.FAK));

        //then
        assertThat(supplySummaryDashboard).isNotNull();
        assertThat(supplySummaryDashboard.getSupplySummaries())
                .containsExactly(
                        supplySummaryBuilder()
                                .carrierId(CARRIER_2)
                                .totalSupply(200)
                                .allocatedPercentage(5)
                                .bookedPercentage(5)
                                .build(),
                        supplySummaryBuilder()
                                .carrierId(CARRIER_1)
                                .totalSupply(100)
                                .allocatedPercentage(10)
                                .bookedPercentage(10)
                                .build(),
                        supplySummaryBuilder()
                                .carrierId(CARRIER_3)
                                .totalSupply(50)
                                .allocatedPercentage(20)
                                .bookedPercentage(20)
                                .build()
                );
    }

    private TenantContext tenantContextFrom(int globalParticipantId) {
        return TenantContext.builder()
                .globalParticipantId(globalParticipantId)
                .build();
    }

    private LightSupply.LightSupplyBuilder lightSupplyBuilder() {
        return LightSupply.builder()
                .uniqueId(UUID.randomUUID().toString())
                .globalParticipantId(TENANT_1)
                .carrierParticipantId(CARRIER_1)
                .yearAndWeek(YEAR_WEEK_1)
                .tradeLane(TRADE_LANE_EU_NA)
                .rateType(RateType.FAK)
                .qty(QUANTITY)
                .allocatedQty(10)
                .allocationBookedQty(5)
                .supplyBookedQty(5);
    }

    private SupplySummary.SupplySummaryBuilder supplySummaryBuilder() {
        return SupplySummary.builder()
                .carrierId(CARRIER_1)
                .totalSupply(QUANTITY)
                .allocatedQty(QUANTITY)
                .bookedQty(QUANTITY)
                .bookedPercentage(100)
                .allocatedPercentage(100);
    }
}

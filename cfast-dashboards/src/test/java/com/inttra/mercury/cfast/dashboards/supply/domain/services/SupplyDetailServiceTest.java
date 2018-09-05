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
import com.inttra.mercury.cfast.dashboards.supply.domain.filters.SupplyDetailFilter;
import com.inttra.mercury.cfast.dashboards.supply.domain.model.SupplyDetail;
import com.inttra.mercury.cfast.dashboards.supply.domain.model.SupplyDetailDashboard;
import com.inttra.mercury.cfast.ddbmodel.RateType;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class SupplyDetailServiceTest {
    private static final int YEAR_WEEK_1 = 201801;
    private static final String TRADE_LANE_EU_NA = "EU-NA";
    private static final int CARRIER_1 = 456;
    private static final int CARRIER_2 = 457;
    private static final int SERVICE_1 = 745;
    private static final int SERVICE_2 = 445;
    private static final int QUANTITY = 10;
    private static final int TENANT_1 = 123;

    @Inject
    @Bindings.SemiAggrSupplyStore
    private Store<String, LightSupply> supplyStore;

    @Inject
    private SupplyDetailService supplyDetailService;

    @Before
    public void setUp() {
        Injector injector = Guice.createInjector(new CustomerDashboardStoreModule(), new CarrierDashboardStoreModule());
        injector.injectMembers(this);
    }

    @Test
    public void shouldFilterByCarrier() {
        //given
        LightSupply supply1 = lightSupplyBuilder().carrierParticipantId(CARRIER_1).build();
        LightSupply supply2 = lightSupplyBuilder().carrierParticipantId(CARRIER_1).build();
        LightSupply supply3 = lightSupplyBuilder().carrierParticipantId(CARRIER_2).build();
        Stream.of(supply1, supply2, supply3).forEach(supplyStore::putItem);

        //when
        SupplyDetailDashboard supplyDetailDashboard = supplyDetailService.supplyDetailDashboard(tenantContextFrom(TENANT_1),
                new SupplyDetailFilter(CARRIER_1, YEAR_WEEK_1, TRADE_LANE_EU_NA, RateType.FAK));

        //then
        assertThat(supplyDetailDashboard).isEqualTo(
                SupplyDetailDashboard.builder()
                        .carrierId(CARRIER_1)
                        .yearWeek(YEAR_WEEK_1)
                        .tradeLane(TRADE_LANE_EU_NA)
                        .rateType(RateType.FAK)
                        .totalSupply(QUANTITY * 2)
                        .supplyDetails(Collections.singletonList(
                                SupplyDetail.builder()
                                        .serviceId(SERVICE_1)
                                        .totalSupply(QUANTITY * 2)
                                        .allocatedQty(QUANTITY * 2)
                                        .allocatedPercentage(100)
                                        .bookedQty(QUANTITY * 2)
                                        .bookedPercentage(100)
                                        .build()))
                        .build()
        );
    }

    @Test
    public void shouldAggregateByService() {
        //given
        LightSupply supply1 = lightSupplyBuilder().serviceId(SERVICE_1).build();
        LightSupply supply2 = lightSupplyBuilder().serviceId(SERVICE_2).build();
        LightSupply supply3 = lightSupplyBuilder().serviceId(SERVICE_1).build();
        Stream.of(supply1, supply2, supply3).forEach(supplyStore::putItem);

        //when
        SupplyDetailDashboard supplyDetailDashboard = supplyDetailService.supplyDetailDashboard(tenantContextFrom(TENANT_1),
                new SupplyDetailFilter(CARRIER_1, YEAR_WEEK_1, TRADE_LANE_EU_NA, RateType.FAK));

        //then
        assertThat(supplyDetailDashboard).isEqualTo(
                SupplyDetailDashboard.builder()
                        .carrierId(CARRIER_1)
                        .yearWeek(YEAR_WEEK_1)
                        .tradeLane(TRADE_LANE_EU_NA)
                        .rateType(RateType.FAK)
                        .totalSupply(QUANTITY * 3)
                        .supplyDetails(Arrays.asList(
                                SupplyDetail.builder()
                                        .serviceId(SERVICE_1)
                                        .totalSupply(QUANTITY * 2)
                                        .allocatedQty(QUANTITY * 2)
                                        .allocatedPercentage(100)
                                        .bookedQty(QUANTITY * 2)
                                        .bookedPercentage(100)
                                        .build(),
                                SupplyDetail.builder()
                                        .serviceId(SERVICE_2)
                                        .totalSupply(QUANTITY)
                                        .allocatedQty(QUANTITY)
                                        .allocatedPercentage(100)
                                        .bookedQty(QUANTITY)
                                        .bookedPercentage(100)
                                        .build()
                        ))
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
                .serviceId(SERVICE_1)
                .allocatedQty(10)
                .allocationBookedQty(5)
                .supplyBookedQty(5);
    }
}

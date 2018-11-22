package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.cfast.dashboards.config.Bindings;
import com.inttra.mercury.cfast.dashboards.config.CarrierDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.config.CustomerDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupplyService;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class LightSupplyServiceTest {
    private static final int GLOBAL_PARTICIPANT_ID_1 = 123;
    private static final int GLOBAL_PARTICIPANT_ID_2 = 124;
    private static final int CARRIER_ID_1 = 147;
    private static final int CARRIER_ID_2 = 741;
    private static final int SERVICE_ID_1 = 266;
    private static final int SERVICE_ID_2 = 266;
    private static final String CONTRACT_ID_1 = "456";
    private static final String CONTRACT_ID_2 = "789";
    private static final String TRADELANE_1 = "963";
    private static final String TRADELANE_2 = "369";

    @Inject
    @Bindings.SemiAggrSupplyStore
    private Store<String, LightSupply> supplyStore;

    @Inject
    private LightSupplyService lightSupplyService;

    @Before
    public void setUp() {
        Injector injector = Guice.createInjector(new CustomerDashboardStoreModule(), new CarrierDashboardStoreModule());
        injector.injectMembers(this);
    }

    @Test
    public void shouldReturnCorrectSupplyWithTradelane() {
        //given
        final LightSupply supply1 = createSupply("1", GLOBAL_PARTICIPANT_ID_1, CARRIER_ID_1, CONTRACT_ID_1, TRADELANE_1, SERVICE_ID_1);
        final LightSupply supply2 = createSupply("2", GLOBAL_PARTICIPANT_ID_1, CARRIER_ID_2, CONTRACT_ID_2, TRADELANE_2, SERVICE_ID_1);
        final LightSupply supply3 = createSupply("3", GLOBAL_PARTICIPANT_ID_2, CARRIER_ID_1, CONTRACT_ID_2, TRADELANE_2, SERVICE_ID_1);
        final LightSupply supply4 = createSupply("4", GLOBAL_PARTICIPANT_ID_2, CARRIER_ID_2, CONTRACT_ID_1, TRADELANE_2, SERVICE_ID_1);
        final LightSupply supply5 = createSupply("5", GLOBAL_PARTICIPANT_ID_2, CARRIER_ID_2, CONTRACT_ID_2, TRADELANE_1, SERVICE_ID_1);
        Stream.of(supply1, supply2, supply3, supply4, supply5).forEach(supplyStore::putItem);

        //when
        final List<LightSupply> returnedSupplies =
                lightSupplyService.getSuppliesBy(GLOBAL_PARTICIPANT_ID_1, CARRIER_ID_1, CONTRACT_ID_1, TRADELANE_1, null);

        //then
        assertThat(returnedSupplies).containsExactly(supply1);
    }

    @Test
    public void shouldReturnCorrectSupply() {
        //given
        final LightSupply supply1 = createSupply("1", GLOBAL_PARTICIPANT_ID_1, CARRIER_ID_1, CONTRACT_ID_1, TRADELANE_1, SERVICE_ID_1);
        final LightSupply supply2 = createSupply("2", GLOBAL_PARTICIPANT_ID_1, CARRIER_ID_2, CONTRACT_ID_2, TRADELANE_2, SERVICE_ID_1);
        final LightSupply supply3 = createSupply("3", GLOBAL_PARTICIPANT_ID_2, CARRIER_ID_1, CONTRACT_ID_2, TRADELANE_2, SERVICE_ID_1);
        final LightSupply supply4 = createSupply("4", GLOBAL_PARTICIPANT_ID_2, CARRIER_ID_2, CONTRACT_ID_1, TRADELANE_2, SERVICE_ID_1);
        final LightSupply supply5 = createSupply("5", GLOBAL_PARTICIPANT_ID_2, CARRIER_ID_2, CONTRACT_ID_2, TRADELANE_1, SERVICE_ID_1);
        Stream.of(supply1, supply2, supply3, supply4, supply5).forEach(supplyStore::putItem);

        //when
        final List<LightSupply> returnedSupplies =
                lightSupplyService.getSuppliesBy(GLOBAL_PARTICIPANT_ID_1, CARRIER_ID_1, CONTRACT_ID_1, null, null);

        //then
        assertThat(returnedSupplies).containsExactly(supply1);
    }

    @Test
    public void shouldFilterByService() {
        //given
        final LightSupply supply1 = createSupply("1", GLOBAL_PARTICIPANT_ID_1, CARRIER_ID_1, CONTRACT_ID_1, TRADELANE_1, SERVICE_ID_1);
        final LightSupply supply2 = createSupply("2", GLOBAL_PARTICIPANT_ID_1, CARRIER_ID_2, CONTRACT_ID_2, TRADELANE_2, SERVICE_ID_2);
        Stream.of(supply1, supply2).forEach(supplyStore::putItem);

        //when
        final List<LightSupply> returnedSupplies =
                lightSupplyService.getSuppliesBy(GLOBAL_PARTICIPANT_ID_1, CARRIER_ID_1, CONTRACT_ID_1, null,  SERVICE_ID_1);

        //then
        assertThat(returnedSupplies).containsExactly(supply1);
    }

    private LightSupply createSupply(String supplyId, int globalParticipantId, int carrierId, String contractId, String tradeLane, int serviceId) {
        return LightSupply.builder()
                .uniqueId(supplyId)
                .globalParticipantId(globalParticipantId)
                .carrierParticipantId(carrierId)
                .contractId(contractId)
                .serviceId(serviceId)
                .tradeLane(tradeLane)
                .build();
    }
}

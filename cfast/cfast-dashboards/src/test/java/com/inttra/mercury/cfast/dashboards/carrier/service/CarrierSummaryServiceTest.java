package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.cfast.dashboards.carrier.arguments.CarrierSummaryArguments;
import com.inttra.mercury.cfast.dashboards.carrier.model.CarrierSummary;
import com.inttra.mercury.cfast.dashboards.config.CarrierDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.config.CustomerDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.util.NumberUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class CarrierSummaryServiceTest {
    private static final int GLOBAL_PARTICIPANT_ID = 123;
    private static final int CARRIER_ID = 456;
    private static final int SERVICE_ID = 452;
    private static final int PRECISION = 0;
    private static final LocalDate NOW = LocalDate.of(2018, 4, 4);
    private static final LocalDate BEFORE = NOW.minusYears(1);
    private static final LocalDate AFTER = NOW.plusYears(1);
    private static final String CONTRACT_ID_1 = "RIVIER";
    private static final String CONTRACT_ID_2 = "BOOT";
    private static final String TRADELANE_1 = "SILKROAD";
    private static final String TRADELANE_2 = "BLACK";

    @Inject
    private Store<String, LightContract> contractStore;

    @Inject
    private Store<SupplyAggrKey, SupplyAggregate> supplyAggregateStore;

    @Inject
    private CarrierSummaryService carrierSummaryService;

    @Before
    public void beforeEach() {
        Injector injector = Guice.createInjector(new CustomerDashboardStoreModule(), new CarrierDashboardStoreModule());
        injector.injectMembers(this);
    }

    @Test
    public void shouldCreateOneCarrierSummary() {
        //given
        final LightContract lightContract1 = createLightContract(CONTRACT_ID_1, CARRIER_ID, 100, 120);
        final LightContract lightContract2 = createLightContract(CONTRACT_ID_2, CARRIER_ID,200, 230);
        final SupplyAggregate supplyAggregate1 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_1, SERVICE_ID,30, 30, 40);
        final SupplyAggregate supplyAggregate2 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_2, SERVICE_ID, 70, 70, 80);
        Stream.of(lightContract1, lightContract2).forEach(contractStore::putItem);
        Stream.of(supplyAggregate1, supplyAggregate2).forEach(supplyAggregateStore::putItem);

        //when
        final List<CarrierSummary> carrierSummaries = carrierSummaryService.getCarrierSummaries(
                CarrierSummaryArguments.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .date(NOW)
                        .contractStatus(ContractStatus.ACTIVE)
                        .build());

        //then
        assertThat(carrierSummaries).containsExactly(
                createCarrierSummary(120, 100, 100, 350)
        );
    }

    @Test
    public void shouldFilterByService() {
        //given
        final LightContract contract1 = createLightContract(CONTRACT_ID_1, CARRIER_ID, 100, 120);
        final LightContract contract2 = createLightContract(CONTRACT_ID_2, CARRIER_ID + 2, 100, 120);
        final SupplyAggregate supplyAggregate1 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_1, SERVICE_ID, 30, 30, 40);
        final SupplyAggregate supplyAggregate2 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_2, SERVICE_ID + 1, 70, 70, 80);
        Stream.of(contract1, contract2).forEach(contractStore::putItem);
        Stream.of(supplyAggregate1, supplyAggregate2).forEach(supplyAggregateStore::putItem);

        //when
        final List<CarrierSummary> carrierSummaries = carrierSummaryService.getCarrierSummaries(
                CarrierSummaryArguments.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .date(NOW)
                        .contractStatus(ContractStatus.ACTIVE)
                        .carrierId(CARRIER_ID)
                        .serviceId(SERVICE_ID)
                        .build());

        //then
        assertThat(carrierSummaries).containsExactly(
                createCarrierSummary(40, 30, 30, 120)
        );
    }

    private CarrierSummary createCarrierSummary(int totalSupplied, int totalAllocated, int totalBooked, int totalMqc) {
        return CarrierSummary.builder()
                .carrierId(CARRIER_ID)
                .suppliedQty(totalSupplied)
                .allocatedQty(totalAllocated)
                .bookedQty(totalBooked)
                .totalMqc(totalMqc)
                .suppliedPercentage(NumberUtils.divideToPercentage(totalSupplied, totalMqc, PRECISION))
                .allocatedPercentage(NumberUtils.divideToPercentage(totalAllocated, totalMqc, PRECISION))
                .bookedPercentage(NumberUtils.divideToPercentage(totalBooked, totalMqc, PRECISION))
                .build();
    }

    private LightContract createLightContract(String contractId, int carriedId, double totalBooked, int totalMqc) {
        return LightContract.builder()
                .carrierParticipantId(carriedId)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .contractNumber(contractId + "Number")
                .uniqueId(contractId)
                .effectiveFrom(BEFORE)
                .effectiveUntil(AFTER)
                .totalBooked(totalBooked)
                .totalMqc(totalMqc)
                .build();
    }

    private SupplyAggregate createSupplyAggregate(String contractId, String tradeLane, int serviceId, int totalAllocated,
                                                  int totalBooked, int totalSupplied) {
        final SupplyAggrKey supplyAggrKey = SupplyAggrKey.builder()
                .carrierId(CARRIER_ID)
                .contractId(contractId)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .tradeLane(tradeLane)
                .serviceId(serviceId)
                .build();
        return SupplyAggregate.builder()
                .key(supplyAggrKey)
                .totalAllocated(totalAllocated)
                .totalBooked(totalBooked)
                .totalQty(totalSupplied)
                .build();
    }
}

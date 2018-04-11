package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.cfast.dashboards.carrier.model.CarrierSummary;
import com.inttra.mercury.cfast.dashboards.carrier.model.ContractSummary;
import com.inttra.mercury.cfast.dashboards.config.CarrierDashboardStoreModule;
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
public class CarrierDashboardServiceTest {
    private static final int GLOBAL_PARTICIPANT_ID = 123;
    private static final int CARRIER_ID = 456;
    private static final int PRECISION = 0;
    private static final LocalDate NOW = LocalDate.of(2018, 4, 4);
    private static final LocalDate BEFORE = NOW.minusYears(1);
    private static final LocalDate AFTER = NOW.plusYears(1);
    private static final String CONTRACT_ID_1 = "RIVIER";
    private static final String CONTRACT_ID_2 = "BOOT";
    private static final String TRADELANE_1 = "SILKROAD";
    private static final String TRADELANE_2 = "BLACK";
    private static final String TRADELANE_3 = "GOLD";

    @Inject
    private Store<String, LightContract> contractStore;

    @Inject
    private Store<SupplyAggrKey, SupplyAggregate> supplyAggregateStore;

    @Inject
    private CarrierDashboardService carrierDashboardService;

    @Before
    public void beforeEach() {
        Injector injector = Guice.createInjector(new CarrierDashboardStoreModule());
        injector.injectMembers(this);
    }

    @Test
    public void shouldCreateOneCarrierSummary() {
        //given
        final LightContract lightContract1 = createLightContract(CONTRACT_ID_1, 100, 120);
        final LightContract lightContract2 = createLightContract(CONTRACT_ID_2, 200, 230);
        final SupplyAggregate supplyAggregate1 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_1, 30, 30, 40);
        final SupplyAggregate supplyAggregate2 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_2, 70, 70, 80);
        Stream.of(lightContract1, lightContract2).forEach(contractStore::putItem);
        Stream.of(supplyAggregate1, supplyAggregate2).forEach(supplyAggregateStore::putItem);

        //when
        final List<CarrierSummary> carrierSummaries = carrierDashboardService.getCarrierSummaries(
                GLOBAL_PARTICIPANT_ID, NOW, ContractStatus.ACTIVE, null);

        //then
        assertThat(carrierSummaries).containsExactly(
                createCarrierSummary(120, 100, 100, 350)
        );
    }

    @Test
    public void shouldCreateOneContractSummary() {
        //given
        final LightContract lightContract = createLightContract(CONTRACT_ID_1, 100, 120);
        final SupplyAggregate supplyAggregate1 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_1, 30, 30, 40);
        final SupplyAggregate supplyAggregate2 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_2, 70, 70, 80);
        Stream.of(lightContract).forEach(contractStore::putItem);
        Stream.of(supplyAggregate1, supplyAggregate2).forEach(supplyAggregateStore::putItem);

        //when
        final List<ContractSummary> contractSummaries = carrierDashboardService.getContractSummaries(
                GLOBAL_PARTICIPANT_ID, CARRIER_ID, NOW, ContractStatus.ACTIVE, null);

        //then
        assertThat(contractSummaries).containsExactly(
                createContractSummary(CONTRACT_ID_1, 120, 100, 120, 100)
        );
    }

    @Test
    public void shouldCreateTwoContractSummaries() {
        //given
        final LightContract lightContract1 = createLightContract(CONTRACT_ID_1, 100, 120);
        final SupplyAggregate supplyAggregate1 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_1, 30, 30, 40);
        final SupplyAggregate supplyAggregate2 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_2, 70, 70, 80);
        final LightContract lightContract2 = createLightContract(CONTRACT_ID_2, 150, 300);
        final SupplyAggregate supplyAggregate3 = createSupplyAggregate(CONTRACT_ID_2, TRADELANE_1, 60, 50, 120);
        final SupplyAggregate supplyAggregate4 = createSupplyAggregate(CONTRACT_ID_2, TRADELANE_2, 30, 30, 50);
        final SupplyAggregate supplyAggregate5 = createSupplyAggregate(CONTRACT_ID_2, TRADELANE_3, 70, 70, 80);
        Stream.of(lightContract1, lightContract2).forEach(contractStore::putItem);
        Stream.of(supplyAggregate1, supplyAggregate2, supplyAggregate3, supplyAggregate4, supplyAggregate5)
                .forEach(supplyAggregateStore::putItem);

        //when
        final List<ContractSummary> contractSummaries = carrierDashboardService.getContractSummaries(
                GLOBAL_PARTICIPANT_ID, CARRIER_ID, NOW, ContractStatus.ACTIVE, null);

        //then
        assertThat(contractSummaries).containsExactly(
                createContractSummary(CONTRACT_ID_1, 120, 100, 120, 100),
                createContractSummary(CONTRACT_ID_2, 300, 150, 250, 160)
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

    private ContractSummary createContractSummary(String contractId, int totalMqc, int totalBooked,
                                                  int totalSupplied, int totalAllocated) {
        return ContractSummary.builder()
                .carrierId(CARRIER_ID)
                .contractId(contractId)
                .contractNumber(contractId + "Number")
                .totalMqc(totalMqc)
                .bookedQty(totalBooked)
                .suppliedQty(totalSupplied)
                .allocatedQty(totalAllocated)
                .bookedPercentage(NumberUtils.divideToPercentage(totalBooked, totalMqc, PRECISION))
                .suppliedPercentage(NumberUtils.divideToPercentage(totalSupplied, totalMqc, PRECISION))
                .allocatedPercentage(NumberUtils.divideToPercentage(totalAllocated, totalMqc, PRECISION))
                .effectiveFrom(BEFORE)
                .effectiveUntil(AFTER)
                .build();
    }

    private LightContract createLightContract(String contractId, double totalBooked, int totalMqc) {
        return LightContract.builder()
                .carrierParticipantId(CARRIER_ID)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .contractNumber(contractId + "Number")
                .uniqueId(contractId)
                .effectiveFrom(BEFORE)
                .effectiveUntil(AFTER)
                .totalBooked(totalBooked)
                .totalMqc(totalMqc)
                .build();
    }

    private SupplyAggregate createSupplyAggregate(String contractId, String tradeLane, int totalAllocated,
                                                  int totalBooked, int totalSupplied) {
        final SupplyAggrKey supplyAggrKey = SupplyAggrKey.builder()
                .carrierId(CARRIER_ID)
                .contractId(contractId)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .tradeLane(tradeLane)
                .build();
        return SupplyAggregate.builder()
                .key(supplyAggrKey)
                .totalAllocated(totalAllocated)
                .totalBooked(totalBooked)
                .totalQty(totalSupplied)
                .build();
    }
}

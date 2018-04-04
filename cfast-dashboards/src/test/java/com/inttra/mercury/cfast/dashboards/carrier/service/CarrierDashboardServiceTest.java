package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.inttra.mercury.cfast.dashboards.carrier.resource.ContractSummary;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class CarrierDashboardServiceTest {
    private static final int GLOBAL_PARTICIPANT_ID = 123;
    private static final int CARRIER_ID = 456;
    private static final String CONTRACT_ID = "RIVIER";
    private static final String CONTRACT_NUMBER = "BOOT";
    private static final LocalDate NOW = LocalDate.of(2018, 4, 4);
    private static final LocalDate BEFORE = NOW.minusYears(1);
    private static final LocalDate AFTER = NOW.plusYears(1);

    @Mock
    private Store<String, LightContract> contractStore;

    @Mock
    private Store<SupplyAggrKey, SupplyAggregate> supplyAggregateStore;

    private CarrierDashboardService carrierDashboardService;

    @Before
    public void beforeEach() {
        carrierDashboardService = new CarrierDashboardService(contractStore, supplyAggregateStore);
    }

    @Test
    public void shouldCreateValidContractSummary() {
        //given
        final LightContract lightContract = createLightContract(100, 120);
        final SupplyAggregate supplyAggregate1 = createSupplyAggregate(30, 30, 40);
        final SupplyAggregate supplyAggregate2 = createSupplyAggregate(70, 70, 80);
        given(contractStore.query(eq(new ContractSummaryContractPredicate(CARRIER_ID, NOW, ContractStatus.ACTIVE))))
                .willReturn(Collections.singletonList(lightContract));
        given(supplyAggregateStore.query(eq(new ContractSummarySupplyAggregatePredicate(GLOBAL_PARTICIPANT_ID, null, CARRIER_ID))))
                .willReturn(Arrays.asList(supplyAggregate1, supplyAggregate2));

        //when
        final List<ContractSummary> contractSummaries = carrierDashboardService.getContractSummaries(
                GLOBAL_PARTICIPANT_ID, CARRIER_ID, NOW, ContractStatus.ACTIVE, null);

        //then
        assertThat(contractSummaries).containsExactly(
                createContractSummary(120, 100, 120, 100));
    }

    private ContractSummary createContractSummary(long totalMqc, double totalBooked, long totalSupplied, long totalAllocated) {
        return ContractSummary.builder()
                .carrierId(CARRIER_ID)
                .contractNumber(CONTRACT_NUMBER)
                .totalMqc(totalMqc)
                .bookedQty(totalBooked)
                .suppliedQty(totalSupplied)
                .allocatedQty(totalAllocated)
                .effectiveFrom(BEFORE)
                .effectiveUntil(AFTER)
                .build();
    }

    private LightContract createLightContract(double totalBooked, int totalMqc) {
        return LightContract.builder()
                .carrierParticipantId(CARRIER_ID)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .contractNumber(CONTRACT_NUMBER)
                .uniqueId(CONTRACT_ID)
                .effectiveFrom(BEFORE)
                .effectiveUntil(AFTER)
                .totalBooked(totalBooked)
                .totalMqc(totalMqc)
                .build();
    }

    private SupplyAggregate createSupplyAggregate(long totalAllocated, double totalBooked, long totalSupplied) {
        final SupplyAggrKey supplyAggrKey = SupplyAggrKey.builder()
                .carrierId(CARRIER_ID)
                .contractId(CONTRACT_ID)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .tradeLane("VISTULA")
                .build();
        return SupplyAggregate.builder()
                .key(supplyAggrKey)
                .totalAllocated(totalAllocated)
                .totalBooked(totalBooked)
                .totalQty(totalSupplied)
                .build();
    }
}

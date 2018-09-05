package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.cfast.dashboards.carrier.arguments.CarrierDetailsArguments;
import com.inttra.mercury.cfast.dashboards.carrier.model.ContractSummary;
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
public class CarrierDetailsServiceTest {
    private static final int GLOBAL_PARTICIPANT_ID = 123;
    private static final int CARRIER_ID = 456;
    private static final int SERVICE_ID = 245;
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
    private CarrierDetailsService carrierDetailsService;

    @Before
    public void beforeEach() {
        Injector injector = Guice.createInjector(new CustomerDashboardStoreModule(), new CarrierDashboardStoreModule());
        injector.injectMembers(this);
    }

    @Test
    public void shouldCreateOneContractSummary() {
        //given
        final LightContract lightContract = createLightContract(CONTRACT_ID_1, 100, 120);
        final SupplyAggregate supplyAggregate1 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_1, SERVICE_ID, 30, 30, 40);
        final SupplyAggregate supplyAggregate2 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_2, SERVICE_ID, 70, 70, 80);
        Stream.of(lightContract).forEach(contractStore::putItem);
        Stream.of(supplyAggregate1, supplyAggregate2).forEach(supplyAggregateStore::putItem);

        //when
        final List<ContractSummary> contractSummaries = carrierDetailsService.getContractSummaries(
                CarrierDetailsArguments.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .carrierId(CARRIER_ID)
                        .date(NOW)
                        .contractStatus(ContractStatus.ACTIVE)
                        .build());

        //then
        assertThat(contractSummaries).containsExactly(
                createContractSummary(CONTRACT_ID_1, 120, 100, 120, 100)
        );
    }

    @Test
    public void shouldCreateTwoContractSummaries() {
        //given
        final LightContract lightContract1 = createLightContract(CONTRACT_ID_1, 100, 120);
        final SupplyAggregate supplyAggregate1 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_1, SERVICE_ID, 30, 30, 40);
        final SupplyAggregate supplyAggregate2 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_2, SERVICE_ID, 70, 70, 80);
        final LightContract lightContract2 = createLightContract(CONTRACT_ID_2, 150, 300);
        final SupplyAggregate supplyAggregate3 = createSupplyAggregate(CONTRACT_ID_2, TRADELANE_1, SERVICE_ID, 60, 50, 120);
        final SupplyAggregate supplyAggregate4 = createSupplyAggregate(CONTRACT_ID_2, TRADELANE_2, SERVICE_ID, 30, 30, 50);
        final SupplyAggregate supplyAggregate5 = createSupplyAggregate(CONTRACT_ID_2, TRADELANE_3, SERVICE_ID, 70, 70, 80);
        Stream.of(lightContract1, lightContract2).forEach(contractStore::putItem);
        Stream.of(supplyAggregate1, supplyAggregate2, supplyAggregate3, supplyAggregate4, supplyAggregate5)
                .forEach(supplyAggregateStore::putItem);

        //when
        final List<ContractSummary> contractSummaries = carrierDetailsService.getContractSummaries(
                CarrierDetailsArguments.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .carrierId(CARRIER_ID)
                        .date(NOW)
                        .contractStatus(ContractStatus.ACTIVE)
                        .build());

        //then
        assertThat(contractSummaries).containsExactly(
                createContractSummary(CONTRACT_ID_2, 300, 150, 250, 160),
                createContractSummary(CONTRACT_ID_1, 120, 100, 120, 100)
        );
    }

    @Test
    public void shouldFilterByService() {
        //given
        final LightContract lightContract = createLightContract(CONTRACT_ID_1, 100, 120);
        final SupplyAggregate supplyAggregate1 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_1, SERVICE_ID, 30, 30, 40);
        final SupplyAggregate supplyAggregate2 = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_2, SERVICE_ID + 1, 70, 70, 80);
        Stream.of(lightContract).forEach(contractStore::putItem);
        Stream.of(supplyAggregate1, supplyAggregate2).forEach(supplyAggregateStore::putItem);

        //when
        final List<ContractSummary> contractSummaries = carrierDetailsService.getContractSummaries(
                CarrierDetailsArguments.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .carrierId(CARRIER_ID)
                        .date(NOW)
                        .contractStatus(ContractStatus.ACTIVE)
                        .serviceId(SERVICE_ID)
                        .build());

        //then
        assertThat(contractSummaries).containsExactly(
                createContractSummary(CONTRACT_ID_1, 120, 30, 40, 30)
        );
    }

    @Test
    public void shouldReturnEmptyIfNoSupplyMatchByService() {
        //given
        final LightContract lightContract = createLightContract(CONTRACT_ID_1, 100, 120);
        final SupplyAggregate supplyAggregate = createSupplyAggregate(CONTRACT_ID_1, TRADELANE_1, SERVICE_ID, 30, 30, 40);
        Stream.of(lightContract).forEach(contractStore::putItem);
        Stream.of(supplyAggregate).forEach(supplyAggregateStore::putItem);

        //when
        final List<ContractSummary> contractSummaries = carrierDetailsService.getContractSummaries(
                CarrierDetailsArguments.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .carrierId(CARRIER_ID)
                        .date(NOW)
                        .contractStatus(ContractStatus.ACTIVE)
                        .serviceId(SERVICE_ID + 1)
                        .build());

        //then
        assertThat(contractSummaries).isEmpty();
    }

    @Test
    public void shouldReturnIfNoSupplyMatch() {
        //given
        final LightContract lightContract = createLightContract(CONTRACT_ID_1, 100, 120);
        Stream.of(lightContract).forEach(contractStore::putItem);

        //when
        final List<ContractSummary> contractSummaries = carrierDetailsService.getContractSummaries(
                CarrierDetailsArguments.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .carrierId(CARRIER_ID)
                        .date(NOW)
                        .contractStatus(ContractStatus.ACTIVE)
                        .build());

        //then
        assertThat(contractSummaries).containsExactly(
                createContractSummary(CONTRACT_ID_1, 120, 0, 0, 0)
        );
    }

    private ContractSummary createContractSummary(String contractId, int totalMqc, int totalBooked,
                                                  int totalSupplied, int totalAllocated) {
        return ContractSummary.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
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

package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.cfast.dashboards.carrier.arguments.CarrierSummaryArguments;
import com.inttra.mercury.cfast.dashboards.carrier.model.CarrierSummary;
import com.inttra.mercury.cfast.dashboards.config.CarrierDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.config.CustomerDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationAddedEvent;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationEventHandler;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationRemovedEvent;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationUpdatedEvent;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractAddedEvent;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractEventHandler;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractUpdatedEvent;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAddedEvent;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyEventHandler;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyRemovedEvent;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyUpdatedEvent;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.util.NumberUtils;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;

public class CarrierSummaryServiceFunctionalTest {
    private static final Predicate<SupplyAggregate> ALL_ITEMS = (s) -> true;
    private static final LocalDateTime DATE_TIME = LocalDateTime.of(2017, 3, 6, 12, 1, 24);
    public static final int PRECISION = 0;
    @Inject
    private ContractEventHandler contractEventHandler;
    @Inject
    private SupplyEventHandler supplyEventHandler;
    @Inject
    private AllocationEventHandler allocationEventHandler;
    @Inject
    private Store<SupplyAggrKey, SupplyAggregate> aggregateStore;
    @Inject
    private CarrierSummaryService carrierSummaryService;

    @Before
    public void setUp() {
        Injector injector = Guice.createInjector(new CustomerDashboardStoreModule(), new CarrierDashboardStoreModule());
        injector.injectMembers(this);
    }

    @Test
    public void shouldSumUpSuppliesQty() {
        //given
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("abcd", 120, 1, 10)));
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("efgh", 120, 2, 14)));
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("ijkl", 124, 2, 77)));
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("ijkl", 124, 1, 150))); //should be ignored of version

        //when
        List<SupplyAggregate> query = aggregateStore.query(ALL_ITEMS);

        //then
        assertThat(query).hasSize(2); // two different carriers
        assertThat(query).contains(createSupplyAggregate(120, 24, 0, 0));
        assertThat(query).contains(createSupplyAggregate(124, 77, 0, 0));
    }

    @Test
    public void shouldSumUpAllocatedQty() {
        //given
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("abcd", 120, 1, 10)));
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a1", "abcd", DATE_TIME, 12, 5)));
        //should be ignored because earlier time
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a1", "abcd", DATE_TIME.minus(1, ChronoUnit.MINUTES), 20, 52)));
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a2", "abcd", DATE_TIME, 35, 12)));

        //when
        List<SupplyAggregate> query = aggregateStore.query(ALL_ITEMS);

        //then
        assertThat(query).hasSize(1); // single carrier
        assertThat(query).contains(createSupplyAggregate(120, 10, 47, 17));
    }

    @Test
    public void shouldSumUpSuppliesAndAllocationsQty() {
        //given
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a2", "abcd", DATE_TIME, 35, 12)));
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("abcd", 120, 1, 44)));
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("efgh", 120, 2, 12)));
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("ijkl", 124, 2, 77)));
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a1", "abcd", DATE_TIME, 12, 5)));
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a3", "ijkl", DATE_TIME, 76, 75)));

        //when
        List<SupplyAggregate> query = aggregateStore.query(ALL_ITEMS);

        //then
        assertThat(query).hasSize(2); // two different carriers
        assertThat(query).contains(createSupplyAggregate(120, 56, 47, 17));
        assertThat(query).contains(createSupplyAggregate(124, 77, 76, 75));
    }

    @Test
    public void shouldHandleUpdatesCorrectly() {
        //given
        SupplyAddedEvent supplyAddedEvent = new SupplyAddedEvent(createSupply("abcd", 120, 1, 44));
        supplyEventHandler.handleEvent(supplyAddedEvent);
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("xyzw", 120, 1, 2000)));
        AllocationAddedEvent allocationAddedEvent = new AllocationAddedEvent(createAllocation("a1", "abcd", DATE_TIME, 12, 5));
        allocationEventHandler.handleEvent(allocationAddedEvent);
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a2", "abcd", DATE_TIME, 1000, 500)));
        LightAllocation allocationUpdate = createAllocation("a1", "abcd", DATE_TIME.plus(1, ChronoUnit.MINUTES), 13, 6);
        allocationEventHandler.handleEvent(new AllocationUpdatedEvent(allocationAddedEvent.getItem(), allocationUpdate));
        LightSupply supplyUpdate = createSupply("abcd", 120, 2, 30);
        supplyEventHandler.handleEvent(new SupplyUpdatedEvent(supplyAddedEvent.getItem(), supplyUpdate));

        //when
        List<SupplyAggregate> query = aggregateStore.query(ALL_ITEMS);

        //then
        assertThat(query).hasSize(1);
        assertThat(query).contains(createSupplyAggregate(120, 2030, 1013, 506));
    }

    @Test
    public void shouldHandleConditionalUpdatesCorrectly() {
        //given
        SupplyAddedEvent supplyAddedEvent = new SupplyAddedEvent(createSupply("abcd", 120, 1, 44));
        AllocationAddedEvent allocationAddedEvent = new AllocationAddedEvent(createAllocation("a1", "abcd", DATE_TIME, 12, 5));
        allocationEventHandler.handleEvent(allocationAddedEvent);
        supplyEventHandler.handleEvent(supplyAddedEvent);
        supplyEventHandler.handleEvent(new SupplyRemovedEvent(supplyAddedEvent.getItem()));
        allocationEventHandler.handleEvent(new AllocationRemovedEvent(allocationAddedEvent.getItem()));

        //when
        List<SupplyAggregate> query = aggregateStore.query(ALL_ITEMS);

        //then
        assertThat(query).hasSize(0);
    }


    @Test
    public void shouldHandleRemovesCorrectly() {
        //given
        SupplyAddedEvent supplyAddedEvent = new SupplyAddedEvent(createSupply("abcd", 120, 1, 44));
        supplyEventHandler.handleEvent(supplyAddedEvent);
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("xyzw", 120, 1, 2000)));
        AllocationAddedEvent allocationAddedEvent = new AllocationAddedEvent(createAllocation("a1", "abcd", DATE_TIME, 12, 5));
        allocationEventHandler.handleEvent(allocationAddedEvent);
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a2", "abcd", DATE_TIME, 1000, 500)));

        allocationEventHandler.handleEvent(new AllocationRemovedEvent(allocationAddedEvent.getItem()));
        supplyEventHandler.handleEvent(new SupplyRemovedEvent(supplyAddedEvent.getItem()));

        //when
        List<SupplyAggregate> query = aggregateStore.query(ALL_ITEMS);

        //then
        assertThat(query).hasSize(1);
        assertThat(query).contains(createSupplyAggregate(120, 2000, 1000, 500));
    }

    @Test
    public void shouldPerformSupplyCalculationsCorrectly() {
        //given
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a1", "abcd", DATE_TIME, 12, 5)));
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a2", "abcd", DATE_TIME, 35, 12)));
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a3", "ijkl", DATE_TIME, 76, 75)));
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("abcd", 120, 1, 44)));
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("efgh", 120, 2, 12)));
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("ijkl", 124, 2, 77)));
        LightContract contract = createContract(120, 200);
        contractEventHandler.handleEvent(new ContractAddedEvent(contract));
        LightContract contractUpdate = createContract(120, 100);
        contractEventHandler.handleEvent(new ContractUpdatedEvent(contract, contractUpdate)); // will be ignored as version has not changed
        contractEventHandler.handleEvent(new ContractAddedEvent(createContract(124, 500)));

        //when
        List<CarrierSummary> carrierSummary = carrierSummaryService.getCarrierSummaries(
                CarrierSummaryArguments.builder()
                        .globalParticipantId(190)
                        .date(DATE_TIME.toLocalDate())
                        .contractStatus(ContractStatus.ACTIVE)
                        .tradeLane("AS-AF")
                        .build());

        //then
        CarrierSummary carrierSummary120 = CarrierSummary.builder()
                .carrierId(120)
                .suppliedQty(56)
                .allocatedQty(47)
                .bookedQty(17)
                .totalMqc(200)
                .suppliedPercentage(NumberUtils.divideToPercentage(56, 200, PRECISION))
                .allocatedPercentage(NumberUtils.divideToPercentage(47, 200, PRECISION))
                .bookedPercentage(NumberUtils.divideToPercentage(17, 200, PRECISION))
                .build();
        CarrierSummary carrierSummary124 = CarrierSummary.builder()
                .carrierId(124)
                .suppliedQty(77)
                .allocatedQty(76)
                .bookedQty(75)
                .totalMqc(500)
                .suppliedPercentage(NumberUtils.divideToPercentage(77, 500, PRECISION))
                .allocatedPercentage(NumberUtils.divideToPercentage(76, 500, PRECISION))
                .bookedPercentage(NumberUtils.divideToPercentage(75, 500, PRECISION))
                .build();
        assertThat(carrierSummary).hasSize(2)
                .contains(carrierSummary120, carrierSummary124);
    }

    private LightContract createContract(int carrierId, int totalMqc) {
        return LightContract.builder()
                .contractNumber("contractId" + carrierId)
                .carrierParticipantId(carrierId)
                .totalMqc(totalMqc)
                .uniqueId("190|CONTRACTID" + carrierId + "|2017-03-05|2017-03-07")
                .effectiveFrom(DATE_TIME.toLocalDate().minus(1, ChronoUnit.DAYS))
                .effectiveUntil(DATE_TIME.toLocalDate().plus(1, ChronoUnit.DAYS))
                .globalParticipantId(190)
                .version(1)
                .build();
    }

    private LightAllocation createAllocation(String allocationId, String supplyId, LocalDateTime lastModified, int allocatedQty, int bookedQty) {
        return LightAllocation.builder()
                .bookedTeu(bookedQty)
                .quantity(allocatedQty)
                .lastModified(lastModified)
                .supplyId(supplyId)
                .allocationId(allocationId)
                .forecastId("5648")
                .build();
    }

    private SupplyAggregate createSupplyAggregate(int carrierId, int qty, int totalAllocated, int totalBooked) {
        SupplyAggrKey key = SupplyAggrKey.builder()
                .globalParticipantId(190)
                .contractId("190|CONTRACTID" + carrierId + "|2017-03-05|2017-03-07")
                .tradeLane("AS-AF")
                .carrierId(carrierId)
                .build();
        return SupplyAggregate.builder()
                .key(key)
                .totalQty(qty)
                .totalAllocated(totalAllocated)
                .totalBooked(totalBooked)
                .build();
    }

    private LightSupply createSupply(String supplyId, int carrierId, int version, int qty) {
        return LightSupply.builder()
                .carrierParticipantId(carrierId)
                .version(version)
                .uniqueId(supplyId)
                .globalParticipantId(190)
                .tradeLane("AS-AF")
                .qty(qty)
                .contractId("190|CONTRACTID" + carrierId + "|2017-03-05|2017-03-07")
                .build();
    }
}

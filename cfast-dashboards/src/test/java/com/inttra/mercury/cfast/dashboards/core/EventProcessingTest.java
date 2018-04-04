package com.inttra.mercury.cfast.dashboards.core;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.cfast.dashboards.carrier.resource.CarrierSummary;
import com.inttra.mercury.cfast.dashboards.carrier.service.CarrierDashboardService;
import com.inttra.mercury.cfast.dashboards.config.CarrierDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationAddedEvent;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationEventHandler;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationRemovedEvent;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationUpdatedEvent;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractAddedEvent;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractEventHandler;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAddedEvent;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyEventHandler;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyRemovedEvent;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyUpdatedEvent;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;

public class EventProcessingTest {
    private static final Predicate<SupplyAggregate> ALL_ITEMS = (s) -> true;
    private static final LocalDateTime DATE_TIME = LocalDateTime.of(2017, 3, 6, 12, 1, 24);
    @Inject
    private ContractEventHandler contractEventHandler;
    @Inject
    private SupplyEventHandler supplyEventHandler;
    @Inject
    private AllocationEventHandler allocationEventHandler;
    @Inject
    private Store<SupplyAggrKey, SupplyAggregate> aggregateStore;
    @Inject
    private CarrierDashboardService carrierDashboardService;

    @Before
    public void setUp() {
        Injector injector = Guice.createInjector(new CarrierDashboardStoreModule());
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
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a1", "abcd", DATE_TIME, 12, 5.00f)));
        //should be ignored because earlier time
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a1", "abcd", DATE_TIME.minus(1, ChronoUnit.MINUTES), 20, 52.01f)));
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a2", "abcd", DATE_TIME, 35, 12.00f)));

        //when
        List<SupplyAggregate> query = aggregateStore.query(ALL_ITEMS);

        //then
        assertThat(query).hasSize(1); // single carrier
        assertThat(query).contains(createSupplyAggregate(120, 10, 47, 17.00f));
    }

    @Test
    public void shouldSumUpSuppliesAndAllocationsQty() {
        //given
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a2", "abcd", DATE_TIME, 35, 12.00f)));
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("abcd", 120, 1, 44)));
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("efgh", 120, 2, 12)));
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("ijkl", 124, 2, 77)));
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a1", "abcd", DATE_TIME, 12, 5.00f)));
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a3", "ijkl", DATE_TIME, 76, 75.00f)));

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
        AllocationAddedEvent allocationAddedEvent = new AllocationAddedEvent(createAllocation("a1", "abcd", DATE_TIME, 12, 5.00f));
        allocationEventHandler.handleEvent(allocationAddedEvent);
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a2", "abcd", DATE_TIME, 1000, 500.00f)));
        LightAllocation allocationUpdate = createAllocation("a1", "abcd", DATE_TIME.plus(1, ChronoUnit.MINUTES), 13, 6.00f);
        allocationEventHandler.handleEvent(new AllocationUpdatedEvent(allocationAddedEvent.getItem(), allocationUpdate));
        LightSupply supplyUpdate = createSupply("abcd", 120, 2, 30);
        supplyEventHandler.handleEvent(new SupplyUpdatedEvent(supplyAddedEvent.getItem(), supplyUpdate));

        //when
        List<SupplyAggregate> query = aggregateStore.query(ALL_ITEMS);

        //then
        assertThat(query).hasSize(1);
        assertThat(query).contains(createSupplyAggregate(120, 2030, 1013, 506.0f));
    }

    @Test
    public void shouldHandleConditionalUpdatesCorrectly() {
        //given
        SupplyAddedEvent supplyAddedEvent = new SupplyAddedEvent(createSupply("abcd", 120, 1, 44));
        AllocationAddedEvent allocationAddedEvent = new AllocationAddedEvent(createAllocation("a1", "abcd", DATE_TIME, 12, 5.00f));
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
        AllocationAddedEvent allocationAddedEvent = new AllocationAddedEvent(createAllocation("a1", "abcd", DATE_TIME, 12, 5.00f));
        allocationEventHandler.handleEvent(allocationAddedEvent);
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a2", "abcd", DATE_TIME, 1000, 500.00f)));

        allocationEventHandler.handleEvent(new AllocationRemovedEvent(allocationAddedEvent.getItem()));
        supplyEventHandler.handleEvent(new SupplyRemovedEvent(supplyAddedEvent.getItem()));

        //when
        List<SupplyAggregate> query = aggregateStore.query(ALL_ITEMS);

        //then
        assertThat(query).hasSize(1);
        assertThat(query).contains(createSupplyAggregate(120, 2000, 1000, 500.0f));
    }

    @Test
    public void shouldPerformSupplyCalculationsCorrectly() {
        //given
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a1", "abcd", DATE_TIME, 12, 5.00f)));
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a2", "abcd", DATE_TIME, 35, 12.00f)));
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation("a3", "ijkl", DATE_TIME, 76, 75.00f)));
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("abcd", 120, 1, 44)));
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("efgh", 120, 2, 12)));
        supplyEventHandler.handleEvent(new SupplyAddedEvent(createSupply("ijkl", 124, 2, 77)));
        contractEventHandler.handleEvent(new ContractAddedEvent(createContract(120, 200)));
        contractEventHandler.handleEvent(new ContractAddedEvent(createContract(124, 500)));

        //when
        List<CarrierSummary> carrierSummary = carrierDashboardService.getCarrierSummaries(190, DATE_TIME.toLocalDate(), ContractStatus.ACTIVE, "AS-AF");

        //then
        CarrierSummary carrierSummary120 = CarrierSummary.builder()
                .carrierId(120)
                .suppliedQty(56)
                .allocatedQty(47)
                .bookedQty(17.0f)
                .totalMqc(200)
                .build();
        CarrierSummary carrierSummary124 = CarrierSummary.builder()
                .carrierId(124)
                .suppliedQty(77)
                .allocatedQty(76)
                .bookedQty(75.0)
                .totalMqc(500)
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

    private LightAllocation createAllocation(String allocationId, String supplyId, LocalDateTime lastModified, int allocatedQty, float bookedQty) {
        return LightAllocation.builder()
                .bookedTeu(bookedQty)
                .quantity(allocatedQty)
                .lastModified(lastModified)
                .supplyId(supplyId)
                .allocationId(allocationId)
                .build();
    }

    private SupplyAggregate createSupplyAggregate(int carrierId, int qty, int totalAllocated, float totalBooked) {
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

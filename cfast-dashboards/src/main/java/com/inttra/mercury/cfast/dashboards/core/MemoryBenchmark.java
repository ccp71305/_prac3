package com.inttra.mercury.cfast.dashboards.core;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationAddedEvent;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationEventHandler;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractAddedEvent;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractEventHandler;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAddedEvent;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyEventHandler;
import io.dropwizard.lifecycle.Managed;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.stream.IntStream;

/**
 * This class is only used to benchmark the memory usage and
 * is not run in production.
 *
 * Use by replacing
 *      bind(StreamingStarter.class).asEagerSingleton();
 * with
 *      bind(MemoryBenchmark.class).asEagerSingleton();
 * in StreamWorkersModule.java
 */
@Singleton
@Slf4j
public class MemoryBenchmark implements Managed {
    private final ContractEventHandler contractEventHandler;
    private final SupplyEventHandler supplyEventHandler;
    private final AllocationEventHandler allocationEventHandler;

    private static final LocalDateTime DATE_TIME = LocalDateTime.of(2017, 3, 6, 12, 1, 24);

    @Inject
    public MemoryBenchmark(Environment environment, ContractEventHandler contractEventHandler,
                           SupplyEventHandler supplyEventHandler, AllocationEventHandler allocationEventHandler) {
        this.contractEventHandler = contractEventHandler;
        this.supplyEventHandler = supplyEventHandler;
        this.allocationEventHandler = allocationEventHandler;
        environment.lifecycle().manage(this);
    }

    @Override
    public void start() throws Exception {
        Thread.sleep(10000);
        log.info("Started memory benchmark.");

        IntStream.range(0, 100_00)
                .mapToObj(this::createContract)
                .forEach(contract -> contractEventHandler.handleEvent(new ContractAddedEvent(contract)));

        final String supplyId = UUID.randomUUID().toString();
        createSupply(supplyId);
        IntStream.range(0, 500_000)
                .mapToObj(id -> createSupply(UUID.randomUUID().toString()))
                .forEach(supply -> supplyEventHandler.handleEvent(new SupplyAddedEvent(supply)));

        IntStream.range(0, 500_000)
                .mapToObj(id -> createAllocation(UUID.randomUUID().toString(), supplyId))
                .forEach(allocation -> allocationEventHandler.handleEvent(new AllocationAddedEvent(allocation)));

        log.info("Finished memory benchmark.");
    }

    @Override
    public void stop() throws Exception {

    }

    private LightContract createContract(int carrierId) {
        return LightContract.builder()
                .contractNumber("contractId" + carrierId)
                .carrierParticipantId(carrierId)
                .totalMqc(9001)
                .uniqueId("190|CONTRACTID" + carrierId + "|2017-03-05|2017-03-07")
                .effectiveFrom(DATE_TIME.toLocalDate().minus(1, ChronoUnit.DAYS))
                .effectiveUntil(DATE_TIME.toLocalDate().plus(1, ChronoUnit.DAYS))
                .globalParticipantId(190)
                .version(1)
                .build();
    }

    private LightAllocation createAllocation(String allocationId, String supplyId) {
        return LightAllocation.builder()
                .bookedTeu(9001)
                .quantity(9001)
                .lastModified(DATE_TIME)
                .supplyId(supplyId)
                .forecastId(UUID.randomUUID().toString())
                .globalParticipantId(190)
                .yearAndWeek(201750)
                .allocationId(allocationId)
                .build();
    }

    private LightSupply createSupply(String supplyId) {
        return LightSupply.builder()
                .carrierParticipantId(123)
                .version(1)
                .uniqueId(supplyId)
                .globalParticipantId(190)
                .tradeLane("AS-AF")
                .qty(9001)
                .contractId("190|CONTRACTID123|2017-03-05|2017-03-07")
                .build();
    }
}

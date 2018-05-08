package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.carrier.arguments.CarrierSummaryArguments;
import com.inttra.mercury.cfast.dashboards.carrier.model.CarrierSummary;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.summary.ContractPredicate;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.summary.SupplyAggregatePredicate;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.inttra.mercury.cfast.dashboards.util.NumberUtils.divideToPercentage;
import static java.util.stream.Collectors.toList;

@Singleton
@Slf4j
public class CarrierSummaryService {
    private static final int PRECISION = 0;
    private final Store<String, LightContract> contractStore;
    private final Store<SupplyAggrKey, SupplyAggregate> supplyAggregateStore;

    @Inject
    public CarrierSummaryService(Store<String, LightContract> contractStore,
                                 Store<SupplyAggrKey, SupplyAggregate> supplyAggregateStore) {
        this.contractStore = contractStore;
        this.supplyAggregateStore = supplyAggregateStore;
    }

    public List<CarrierSummary> getCarrierSummaries(CarrierSummaryArguments arguments) {
        List<LightContract> contracts = contractStore.query(
                new ContractPredicate(arguments.getContractStatus(), arguments.getDate(), arguments.getGlobalParticipantId(), arguments.getCarrierId()));

        Map<Integer, List<LightContract>> carrierIdToContracts = contracts.stream()
                .collect(Collectors.groupingBy(LightContract::getCarrierParticipantId));

        List<SupplyAggregate> supplyAggregates = supplyAggregateStore.query(
                new SupplyAggregatePredicate(arguments.getServiceId(), arguments.getCarrierId(), arguments.getTradeLane(), arguments.getGlobalParticipantId()));

        Map<String, List<SupplyAggregate>> suppliesByContract = supplyAggregates.stream()
                .collect(Collectors.groupingBy(supplyAggregate -> supplyAggregate.getKey().getContractId()));

        return carrierIdToContracts.entrySet().stream()
                .map(entry -> createCarrierSummary(entry.getKey(), entry.getValue(), suppliesByContract))
                .sorted(Comparator.comparingInt(CarrierSummary::getTotalMqc).reversed())
                .collect(toList());
    }

    private CarrierSummary createCarrierSummary(int carrierId, List<LightContract> contracts, Map<String, List<SupplyAggregate>> suppliesByContract) {
        int totalMqc = 0;
        int totalSupplied = 0;
        int totalAllocated = 0;
        int totalBooked = 0;

        for (LightContract contract : contracts) {
            final List<SupplyAggregate> supplyAggregates = suppliesByContract.getOrDefault(contract.getUniqueId(), Collections.emptyList());

            final List<SupplyAggregate> supplyAggregatesForCarrier = supplyAggregates
                    .stream()
                    .filter(supplyAggregate -> supplyAggregate.getKey().getCarrierId() == carrierId)
                    .collect(toList());

            totalSupplied += supplyAggregatesForCarrier.stream().mapToInt(SupplyAggregate::getTotalQty).sum();
            totalAllocated += supplyAggregatesForCarrier.stream().mapToInt(SupplyAggregate::getTotalAllocated).sum();
            totalBooked += supplyAggregatesForCarrier.stream().mapToInt(SupplyAggregate::getTotalBooked).sum();

            totalMqc += contract.getTotalMqc();
        }

        return CarrierSummary.builder()
                .carrierId(carrierId)
                .totalMqc(totalMqc)
                .suppliedQty(totalSupplied)
                .allocatedQty(totalAllocated)
                .bookedQty(totalBooked)
                .allocatedPercentage(divideToPercentage(totalAllocated, totalMqc, PRECISION))
                .suppliedPercentage(divideToPercentage(totalSupplied, totalMqc, PRECISION))
                .bookedPercentage(divideToPercentage(totalBooked, totalMqc, PRECISION))
                .build();
    }
}

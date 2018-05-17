package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.carrier.arguments.CarrierDetailsArguments;
import com.inttra.mercury.cfast.dashboards.carrier.model.ContractSummary;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.details.ContractPredicate;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.details.SupplyAggregatePredicate;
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
public class CarrierDetailsService {
    private static final int PRECISION = 0;
    private final Store<String, LightContract> contractStore;
    private final Store<SupplyAggrKey, SupplyAggregate> supplyAggregateStore;

    @Inject
    public CarrierDetailsService(Store<String, LightContract> contractStore,
                                 Store<SupplyAggrKey, SupplyAggregate> supplyAggregateStore) {
        this.contractStore = contractStore;
        this.supplyAggregateStore = supplyAggregateStore;
    }

    public List<ContractSummary> getContractSummaries(CarrierDetailsArguments arguments) {
        List<LightContract> contracts = contractStore
                .query(new ContractPredicate(arguments.getGlobalParticipantId(), arguments.getCarrierId(), arguments.getDate(), arguments.getContractStatus()));

        List<SupplyAggregate> supplyAggregates = supplyAggregateStore
                .query(new SupplyAggregatePredicate(arguments.getGlobalParticipantId(), arguments.getTradeLane(), arguments.getCarrierId(), arguments.getServiceId()));

        Map<String, List<SupplyAggregate>> suppliesByContract = supplyAggregates.stream()
                .collect(Collectors.groupingBy(supplyAggregate -> supplyAggregate.getKey().getContractId()));

        return contracts.stream()
                .map(contract -> {
                    final List<SupplyAggregate> supplyAggregatesForContract =
                            suppliesByContract.getOrDefault(contract.getUniqueId(), Collections.emptyList());
                    return createContractSummary(arguments.getCarrierId(), contract, supplyAggregatesForContract);
                })
                .filter(contractSummary -> arguments.getServiceId() == null || hasQuantities(contractSummary))
                .sorted(Comparator.comparingInt(ContractSummary::getTotalMqc).reversed())
                .collect(toList());
    }

    private ContractSummary createContractSummary(int carrierId, LightContract contract, List<SupplyAggregate> supplyAggregates) {
        final int totalAllocated = supplyAggregates.stream().mapToInt(SupplyAggregate::getTotalAllocated).sum();
        final int totalSupplied = supplyAggregates.stream().mapToInt(SupplyAggregate::getTotalQty).sum();
        final int totalBooked = supplyAggregates.stream().mapToInt(SupplyAggregate::getTotalBooked).sum();
        final int totalMqc = contract.getTotalMqc();
        return ContractSummary.builder()
                .carrierId(carrierId)
                .contractId(contract.getUniqueId())
                .contractNumber(contract.getContractNumber())
                .effectiveFrom(contract.getEffectiveFrom())
                .effectiveUntil(contract.getEffectiveUntil())
                .totalMqc(totalMqc)
                .allocatedQty(totalAllocated)
                .suppliedQty(totalSupplied)
                .bookedQty(totalBooked)
                .allocatedPercentage(divideToPercentage(totalAllocated, totalMqc, PRECISION))
                .suppliedPercentage(divideToPercentage(totalSupplied, totalMqc, PRECISION))
                .bookedPercentage(divideToPercentage(totalBooked, totalMqc, PRECISION))
                .build();
    }

    private boolean hasQuantities(ContractSummary contractSummary) {
        return contractSummary.getSuppliedQty() != 0
                || contractSummary.getAllocatedQty() != 0
                || contractSummary.getBookedQty() != 0;
    }
}

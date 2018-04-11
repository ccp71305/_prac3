package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.carrier.model.CarrierSummary;
import com.inttra.mercury.cfast.dashboards.carrier.model.ContractSummary;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.ContractSummaryContractPredicate;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.ContractSummarySupplyAggregatePredicate;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.util.NumberUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Singleton
@Slf4j
public class CarrierDashboardService {
    private static final int PRECISION = 0;
    private final Store<String, LightContract> contractStore;
    private final Store<SupplyAggrKey, SupplyAggregate> supplyAggregateStore;

    @Inject
    public CarrierDashboardService(Store<String, LightContract> contractStore,
                                   Store<SupplyAggrKey, SupplyAggregate> supplyAggregateStore) {
        this.contractStore = contractStore;
        this.supplyAggregateStore = supplyAggregateStore;
    }

    public List<ContractSummary> getContractSummaries(int globalParticipantId, int carrierId, LocalDate date,
                                                      ContractStatus contractStatus, String tradeLane) {
        List<LightContract> contracts = contractStore
                .query(new ContractSummaryContractPredicate(globalParticipantId, carrierId, date, contractStatus));

        List<SupplyAggregate> supplyAggregates = supplyAggregateStore
                .query(new ContractSummarySupplyAggregatePredicate(globalParticipantId, tradeLane, carrierId));

        Map<String, List<SupplyAggregate>> suppliesByContract = supplyAggregates.stream()
                .collect(Collectors.groupingBy(supplyAggregate -> supplyAggregate.getKey().getContractId()));

        return contracts.stream()
                .map(contract -> {
                    final List<SupplyAggregate> supplyAggregatesForContract =
                            suppliesByContract.getOrDefault(contract.getUniqueId(), Collections.emptyList());
                    return createContractSummary(carrierId, contract, supplyAggregatesForContract);
                })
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
                .allocatedPercentage(NumberUtils.divideToPercentage(totalAllocated, totalMqc, PRECISION))
                .suppliedPercentage(NumberUtils.divideToPercentage(totalSupplied, totalMqc, PRECISION))
                .bookedPercentage(NumberUtils.divideToPercentage(totalBooked, totalMqc, PRECISION))
                .build();
    }

    public List<CarrierSummary> getCarrierSummaries(int globalParticipantId, LocalDate date, ContractStatus contractStatus, String tradeLane) {
        List<LightContract> contracts = contractStore.query(contract ->
                globalParticipantId == contract.getGlobalParticipantId() &&
                        contractStatus == ContractStatus.ACTIVE ? contract.isActive(date) : contract.isFuture(date));

        Map<Integer, List<LightContract>> carrierIdToContracts = contracts.stream()
                .collect(Collectors.groupingBy(LightContract::getCarrierParticipantId));

        List<SupplyAggregate> supplyAggregates = supplyAggregateStore.query(supplyAggregate -> {
            SupplyAggrKey key = supplyAggregate.getKey();
            return key.getGlobalParticipantId() == globalParticipantId
                    && (StringUtils.isBlank(tradeLane) || key.getTradeLane().equals(tradeLane));
        });

        Map<String, List<SupplyAggregate>> suppliesByContract = supplyAggregates.stream()
                .collect(Collectors.groupingBy(supplyAggregate -> supplyAggregate.getKey().getContractId()));

        return carrierIdToContracts.entrySet().stream()
                .map(entry -> createCarrierSummary(entry.getKey(), entry.getValue(), suppliesByContract))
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
                .allocatedPercentage(NumberUtils.divideToPercentage(totalAllocated, totalMqc, PRECISION))
                .suppliedPercentage(NumberUtils.divideToPercentage(totalSupplied, totalMqc, PRECISION))
                .bookedPercentage(NumberUtils.divideToPercentage(totalBooked, totalMqc, PRECISION))
                .build();
    }
}

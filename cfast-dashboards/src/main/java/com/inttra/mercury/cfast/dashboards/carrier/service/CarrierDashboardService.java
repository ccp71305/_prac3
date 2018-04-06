package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.carrier.resource.CarrierSummary;
import com.inttra.mercury.cfast.dashboards.carrier.resource.ContractSummary;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.util.NumberUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Singleton
@Slf4j
public class CarrierDashboardService {
    private final Store<String, LightContract> contractStore;
    private final Store<SupplyAggrKey, SupplyAggregate> supplyAggregateStore;

    @Inject
    public CarrierDashboardService(Store<String, LightContract> contractStore,
                                   Store<SupplyAggrKey, SupplyAggregate> supplyAggregateStore) {
        this.contractStore = contractStore;
        this.supplyAggregateStore = supplyAggregateStore;
    }

    public List<ContractSummary> getContractSummaries(int globalParticipantId, int carrierId, LocalDate date, ContractStatus contractStatus, String tradeLane) {
        List<LightContract> contracts = contractStore
                .query(new ContractSummaryContractPredicate(carrierId, date, contractStatus));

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
        final long totalAllocated = supplyAggregates.stream().mapToLong(SupplyAggregate::getTotalAllocated).sum();
        final long totalSupplied= supplyAggregates.stream().mapToLong(SupplyAggregate::getTotalQty).sum();
        final double totalBooked = supplyAggregates.stream().mapToDouble(SupplyAggregate::getTotalBooked).sum();
        final int totalMqc = contract.getTotalMqc();
        return ContractSummary.builder()
                .carrierId(carrierId)
                .contractNumber(contract.getContractNumber())
                .effectiveFrom(contract.getEffectiveFrom())
                .effectiveUntil(contract.getEffectiveUntil())
                .totalMqc(totalMqc)
                .allocatedQty(totalAllocated)
                .suppliedQty(totalSupplied)
                .bookedQty(totalBooked)
                .allocatedPercentage(NumberUtils.divideToPercentage(totalAllocated, totalMqc, 2))
                .suppliedPercentage(NumberUtils.divideToPercentage(totalSupplied, totalMqc, 2))
                .bookedPercentage(NumberUtils.divideToPercentage(totalBooked, totalMqc, 2))
                .build();
    }

    public List<CarrierSummary> getCarrierSummaries(int globalParticipantId, LocalDate date, ContractStatus contractStatus, String tradeLane) {
        List<LightContract> contracts = contractStore.query(contract ->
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

        return calculateCarrierSummaries(tradeLane, carrierIdToContracts, suppliesByContract);
    }

    private List<CarrierSummary> calculateCarrierSummaries(String tradeLane, Map<Integer, List<LightContract>> carrierIdToContracts, Map<String, List<SupplyAggregate>> suppliesByContract) {
        List<CarrierSummary> carrierSummaries = new ArrayList<>();
        carrierIdToContracts.forEach((carrierId, contractsList) -> {
            long totalMqc = 0;
            long totalSupplied = 0;
            long totalAllocated = 0;
            double totalBooked = 0d;
            double totalBookedBySupply = 0d;
            for (LightContract contract : contractsList) {
                List<SupplyAggregate> supplyAggregates1 = suppliesByContract.get(contract.getUniqueId());
                if (supplyAggregates1 != null) {
                    for (SupplyAggregate aggr : supplyAggregates1) {
                        if (aggr.getKey().getCarrierId() == carrierId) {
                            totalSupplied += aggr.getTotalQty();
                            totalAllocated += aggr.getTotalAllocated();
                            totalBookedBySupply += aggr.getTotalBooked();
                        }
                    }
                }
                totalMqc += contract.getTotalMqc();
                totalBooked += contract.getTotalBooked();
            }
            CarrierSummary summary = CarrierSummary.builder()
                    .carrierId(carrierId)
                    .totalMqc(totalMqc)
                    .suppliedQty(totalSupplied)
                    .allocatedQty(totalAllocated)
                    .bookedQty(StringUtils.isBlank(tradeLane) ? totalBooked : totalBookedBySupply)
                    .build();
            carrierSummaries.add(summary);
        });
        return carrierSummaries;
    }
}

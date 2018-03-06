package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cfast.dashboards.carrier.resource.CarrierSummary;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggrKey;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class CarrierDashboardService {
    private final Store<String, LightContract> contractStore;
    private final Store<SupplyAggrKey, SupplyAggregate> supplyAggregateStore;
    private final Store<String, LightSupply> supplyFlat;

    @Inject
    public CarrierDashboardService(Store<String, LightContract> contractStore,
                                   Store<SupplyAggrKey, SupplyAggregate> supplyAggregateStore,
                                   @Named("semiAggrSupplyStore") Store<String, LightSupply> supplyFlat) {
        this.contractStore = contractStore;
        this.supplyAggregateStore = supplyAggregateStore;
        this.supplyFlat = supplyFlat;
    }

    public List<CarrierSummary> getCarrierSummary(int tenantId, LocalDate date, ContractStatus contractStatus, String tradeLane) {
        List<LightContract> contracts = contractStore.query(contract ->
                contractStatus == ContractStatus.ACTIVE ? contract.isActive(date): contract.isFuture(date));

        Map<Integer, List<LightContract>> carrierIdToContracts = contracts.stream()
                .collect(Collectors.groupingBy(LightContract::getCarrierParticipantId));

        List<SupplyAggregate> supplyAggregates = supplyAggregateStore.query(supplyAggregate -> {
            SupplyAggrKey key = supplyAggregate.getKey();
            return key.getGlobalParticipantId() == tenantId
                    && (tradeLane == null || key.getTradeLane().equals(tradeLane));
        });

        Map<String, List<SupplyAggregate>> suppliesByContract = supplyAggregates.stream()
                .collect(Collectors.groupingBy(supplyAggregate -> supplyAggregate.getKey().getContractId()));

        return getCarrierSummaries(tradeLane, carrierIdToContracts, suppliesByContract);
    }

    private List<CarrierSummary> getCarrierSummaries(String tradeLane, Map<Integer, List<LightContract>> carrierIdToContracts, Map<String, List<SupplyAggregate>> suppliesByContract) {
        List<CarrierSummary> carrierSummaries = new ArrayList<>();
        carrierIdToContracts.forEach((k, v) -> {
            CarrierSummary summary = new CarrierSummary();
            summary.setCarrierId(k);
            long totalMqc = 0;
            long totalSupplied = 0;
            long totalAllocated = 0;
            double totalBooked = 0d;
            double totalBookedBySupply = 0d;
            for (LightContract contract : v) {
                List<SupplyAggregate> supplyAggregates1 = suppliesByContract.get(contract.getUniqueId());
                if (supplyAggregates1 != null) {
                    for (SupplyAggregate aggr : supplyAggregates1) {
                        if (aggr.getKey().getCarrierId() == k) {
                            totalSupplied += aggr.getTotalQty();
                            totalAllocated += aggr.getTotalAllocated();
                            totalBookedBySupply += aggr.getTotalBooked();
                        }
                    }
                }
                totalMqc += contract.getTotalMqc();
                totalBooked += contract.getTotalBooked();
            }
            summary.setTotalMqc(totalMqc);
            summary.setSuppliedQty(totalSupplied);
            summary.setAllocatedQty(totalAllocated);
            summary.setBookedQty(tradeLane == null ? totalBooked : totalBookedBySupply);
            carrierSummaries.add(summary);
        });
        return carrierSummaries;
    }
}

package com.inttra.mercury.cfast.dashboards.supply.domain.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.config.Bindings;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.core.tenant.TenantContext;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.supply.domain.filters.SupplyDetailFilter;
import com.inttra.mercury.cfast.dashboards.supply.domain.model.SupplyDetail;
import com.inttra.mercury.cfast.dashboards.supply.domain.model.SupplyDetailDashboard;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.inttra.mercury.cfast.dashboards.util.NumberUtils.divideToPercentage;
import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

@Singleton
public class SupplyDetailService {
    private static final int PRECISION = 0;

    private final Store<String, LightSupply> supplyStore;

    @Inject
    public SupplyDetailService(@Bindings.SemiAggrSupplyStore Store<String, LightSupply> supplyStore) {
        this.supplyStore = supplyStore;
    }

    public SupplyDetailDashboard supplyDetailDashboard(TenantContext tenantContext, SupplyDetailFilter supplyDetailFilter) {
        List<LightSupply> supplies = supplyStore.query(supplyDetailFilter.and(tenantContext));

        Map<Integer, List<LightSupply>> suppliesByService = supplies.stream()
                .collect(groupingBy(LightSupply::getServiceId));

        List<SupplyDetail> supplyDetails = suppliesByService.entrySet().stream()
                .map(entry -> supplyDetailFrom(entry.getKey(), entry.getValue()))
                .collect(toList());

        List<SupplyDetail> sortedSupplyDetails = supplyDetails.stream()
                .sorted(orderComparator()).collect(Collectors.toList());

        return SupplyDetailDashboard.builder()
                .carrierId(supplyDetailFilter.getCarrierId())
                .totalSupply(supplies.stream().mapToInt(LightSupply::getQty).sum())
                .rateType(supplyDetailFilter.getRateType())
                .yearWeek(supplyDetailFilter.getYearWeek())
                .tradeLane(supplyDetailFilter.getTradeLane())
                .supplyDetails(sortedSupplyDetails)
                .build();
    }

    private SupplyDetail supplyDetailFrom(int serviceId, List<LightSupply> supplies) {
        int totalSupply = supplies.stream().mapToInt(LightSupply::getQty).sum();
        int allocatedQty = supplies.stream().mapToInt(LightSupply::getAllocatedQty).sum();
        int supplyBookedQty = supplies.stream().mapToInt(LightSupply::getSupplyBookedQty).sum();
        int allocationBookedQty = supplies.stream().mapToInt(LightSupply::getAllocationBookedQty).sum();
        int bookedQty = supplyBookedQty + allocationBookedQty;

        return SupplyDetail.builder()
                .serviceId(serviceId)
                .totalSupply(totalSupply)
                .allocatedQty(allocatedQty)
                .allocatedPercentage(divideToPercentage(allocatedQty, totalSupply, PRECISION))
                .bookedQty(bookedQty)
                .bookedPercentage(divideToPercentage(bookedQty, totalSupply, PRECISION))
                .build();
    }

    private Comparator<SupplyDetail> orderComparator() {
        Comparator<SupplyDetail> byTotalSupply = comparing(SupplyDetail::getTotalSupply).reversed();
        Comparator<SupplyDetail> byAllocatedPercentage = comparing(SupplyDetail::getAllocatedPercentage);
        Comparator<SupplyDetail> byBookedPercentage = comparing(SupplyDetail::getBookedPercentage);

        return byTotalSupply
                .thenComparing(byAllocatedPercentage)
                .thenComparing(byBookedPercentage);
    }
}

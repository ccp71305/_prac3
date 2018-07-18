package com.inttra.mercury.cfast.dashboards.supply.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.config.Bindings;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.core.tenant.TenantContext;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.supply.model.SupplySummary;
import com.inttra.mercury.cfast.dashboards.supply.model.SupplySummaryDashboard;
import com.inttra.mercury.cfast.ddbmodel.RateType;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;

import static com.inttra.mercury.cfast.dashboards.util.NumberUtils.divideToPercentage;
import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

@Singleton
public class SupplySummaryService {
    private static final int PRECISION = 0;

    private final Store<String, LightSupply> supplyStore;

    @Inject
    public SupplySummaryService(@Bindings.SemiAggrSupplyStore Store<String, LightSupply> supplyStore) {
        this.supplyStore = supplyStore;
    }

    public SupplySummaryDashboard supplySummaryDashboard(TenantContext tenantContext, int yearWeek,
                                                         String tradeLane, RateType rateType) {
        List<LightSupply> supplies = supplyStore.query(filterPredicate(tenantContext, yearWeek, tradeLane, rateType));

        Map<Integer, List<LightSupply>> suppliesByCarrier = supplies.stream()
                .collect(groupingBy(LightSupply::getCarrierParticipantId));

        List<SupplySummary> supplySummaries = suppliesByCarrier.entrySet().stream()
                .map(entry -> supplySummaryFrom(entry.getKey(), entry.getValue()))
                .collect(toList());

        List<SupplySummary> sortedSupplySummaries = supplySummaries.stream()
                .sorted(orderComparator()).collect(toList());

        return SupplySummaryDashboard.builder()
                .supplySummaries(sortedSupplySummaries)
                .build();
    }

    private SupplySummary supplySummaryFrom(int carrierId, List<LightSupply> supplies) {
        int totalSupply = supplies.stream().mapToInt(LightSupply::getQty).sum();
        int allocatedQty = supplies.stream().mapToInt(LightSupply::getAllocatedQty).sum();
        int supplyBookedQty = supplies.stream().mapToInt(LightSupply::getSupplyBookedQty).sum();
        int allocationBookedQty = supplies.stream().mapToInt(LightSupply::getAllocationBookedQty).sum();
        int bookedQty = supplyBookedQty + allocationBookedQty;

        return SupplySummary.builder()
                .carrierId(carrierId)
                .totalSupply(totalSupply)
                .allocatedQty(allocatedQty)
                .allocatedPercentage(divideToPercentage(allocatedQty, totalSupply, PRECISION))
                .bookedQty(bookedQty)
                .bookedPercentage(divideToPercentage(bookedQty, totalSupply, PRECISION))
                .build();
    }

    private Comparator<SupplySummary> orderComparator() {
        Comparator<SupplySummary> byTotalSupply = comparing(SupplySummary::getTotalSupply).reversed();
        Comparator<SupplySummary> byAllocatedPercentage = comparing(SupplySummary::getAllocatedPercentage);
        Comparator<SupplySummary> byBookedPercentage = comparing(SupplySummary::getBookedPercentage);

        return byTotalSupply
                .thenComparing(byAllocatedPercentage)
                .thenComparing(byBookedPercentage);
    }

    private Predicate<LightSupply> filterPredicate(TenantContext tenantContext, int yearWeek,
                                                   String tradeLane, RateType rateType) {
        return supply -> tenantContext.test(supply)
                && supply.getYearAndWeek() == yearWeek
                && Objects.equals(supply.getTradeLane(), tradeLane)
                && supply.getRateType() == rateType;
    }
}

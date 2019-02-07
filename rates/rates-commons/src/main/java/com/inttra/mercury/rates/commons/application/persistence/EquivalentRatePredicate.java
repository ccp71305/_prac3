package com.inttra.mercury.rates.commons.application.persistence;

import com.inttra.mercury.rates.commons.application.DateRangeOverlapPredicate;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.Carrier;
import com.inttra.mercury.rates.commons.domain.model.RateOwner;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class EquivalentRatePredicate implements Predicate<CanonicalRate> {
    private final CanonicalRate sampleRate;
    private final DateRangeOverlapPredicate dateRangeOverlapPredicate;

    EquivalentRatePredicate(CanonicalRate sampleRate) {
        this.sampleRate = sampleRate;
        dateRangeOverlapPredicate = new DateRangeOverlapPredicate(sampleRate.getEffectiveFrom(), sampleRate.getEffectiveUntil());
    }

    @Override
    public boolean test(CanonicalRate rate) {
        return rate.isValid() && dateRangeOverlapPredicate.test(rate)
                && isSameRateOwner(sampleRate.getRateOwner(), rate.getRateOwner())
                && isSameCarrier(sampleRate.getCarrier(), rate.getCarrier())
                && isSameLocation(sampleRate.getOrigin(), rate.getOrigin())
                && isSameLocation(sampleRate.getDestination(), rate.getDestination())
                && isSameTranshipment(sampleRate.getTransshipments(), rate.getTransshipments())
                && Objects.equals(sampleRate.getContainerType(), rate.getContainerType())
                && Objects.equals(sampleRate.getDangerousGoodsIndicator(), rate.getDangerousGoodsIndicator())
                && Objects.equals(sampleRate.getReeferDryUseIndicator(), rate.getReeferDryUseIndicator())
                && Objects.equals(sampleRate.getCommodityCategory(), rate.getCommodityCategory())
                && Objects.equals(sampleRate.getServiceName(), rate.getServiceName())
                && Objects.equals(sampleRate.getTradeLane(), rate.getTradeLane())
                && Objects.equals(sampleRate.getMoveType(), rate.getMoveType())
                && Objects.equals(sampleRate.getCalculationType(), rate.getCalculationType())
                && Objects.equals(sampleRate.getContractNumber(), rate.getContractNumber())
                && Objects.equals(sampleRate.getNacCustomer(), rate.getNacCustomer())
                && isSameRouting(sampleRate.getRouting(), rate.getRouting())
                && isSameCommodities(sampleRate.getIncludedCommodities(), rate.getIncludedCommodities())
                && isSameCommodities(sampleRate.getExcludedCommodities(), rate.getExcludedCommodities());
    }

    private boolean isSameRouting(List<CanonicalLocation> routing1, List<CanonicalLocation> routing2) {
        if (routing1 == null && routing2 == null) {
            return true;
        }
        return routing1 != null && routing2 != null
                && routing1.size() == routing2.size()
                && routing1.containsAll(routing2);
    }

    private boolean isSameCommodities(List<String> commodities1, List<String> commodities2) {
        if (commodities1 == null && commodities2 == null) {
            return true;
        }
        return commodities1 != null && commodities2 != null
                && commodities1.size() == commodities2.size()
                && commodities1.containsAll(commodities2);
    }

    private boolean isSameTranshipment(List<CanonicalLocation> transshipment1, List<CanonicalLocation> transshipment2) {
        if (transshipment1 == null && transshipment2 == null) {
            return true;
        }
        if (transshipment1 != null && transshipment2 != null
                && transshipment1.size() == transshipment2.size()) {
            List<String> unlocs1 = transshipment1.stream()
                    .map(CanonicalLocation::getUnloCode)
                    .sorted()
                    .collect(Collectors.toList());
            List<String> unlocs2 = transshipment2.stream()
                    .map(CanonicalLocation::getUnloCode)
                    .sorted()
                    .collect(Collectors.toList());
            return unlocs1.equals(unlocs2);
        }
        return false;
    }

    private boolean isSameLocation(CanonicalLocation location1, CanonicalLocation location2) {
        return location1 != null && location2 != null
                && Objects.equals(location1.getUnloCode(), location2.getUnloCode());
    }

    private boolean isSameCarrier(Carrier carrier1, Carrier carrier2) {
        return carrier1 != null && carrier2 != null
                && Objects.equals(carrier1.getScac(), carrier2.getScac());
    }

    private boolean isSameRateOwner(RateOwner rateOwner1, RateOwner rateOwner2) {
        return rateOwner1 != null && rateOwner2 != null
                && Objects.equals(rateOwner1.getGlobalParentId(), rateOwner2.getGlobalParentId());
    }
}
package com.inttra.mercury.rates.commons.application;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.api.v1.CommodityCategoryType;
import com.inttra.mercury.rates.commons.api.v1.Rate;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.Carrier;
import com.inttra.mercury.rates.commons.domain.model.ChargeCodes;
import com.inttra.mercury.rates.commons.domain.model.Customer;
import com.inttra.mercury.rates.commons.domain.model.Money;
import com.inttra.mercury.rates.commons.domain.model.RateBasis;
import com.inttra.mercury.rates.commons.domain.model.RateOwner;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Singleton
public class RateToCanonicalMapper implements Function<Rate, CanonicalRate> {

    @Override
    public CanonicalRate apply(Rate rate) {
        List<CanonicalCharge> canonicalCharges = getCharges(rate);
        CommodityCategoryType commodityCategory = rate.getCommodityCategory();
        CanonicalRate canonicalRate = CanonicalRate.builder()
                .effectiveFrom(rate.getEffectiveFrom())
                .effectiveUntil(rate.getEffectiveUntil())
                .calculationType(asString(rate.getCalculationType()))
                .commodityCategory(asString(commodityCategory == null ? null : commodityCategory.getCommodityCategoryKind()))
                .transitTimeInDays(rate.getTransitTimeInDays())
                .serviceName(rate.getServiceName())
                .reeferDryUseIndicator(rate.isReeferDryUseIndicator())
                .moveType(asString(rate.getServiceMode()))
                .containerType(rate.getContainerType())
                .dangerousGoodsIndicator(rate.isDangerousGoodsIndicator())
                .excludedCommodities(commodityCategory == null || commodityCategory.getExcludedCommodities() == null
                        ? null : commodityCategory.getExcludedCommodities().getCommodity())
                .includedCommodities(commodityCategory == null || commodityCategory.getIncludedCommodities() == null
                        ? null : commodityCategory.getIncludedCommodities().getCommodity())
                .charges(canonicalCharges)
                .comments(rate.getComments())
                .build();

        if (rate.getLocationFrom() != null) {
            CanonicalLocation origin = CanonicalLocation.builder()
                    .unloCode(rate.getLocationFrom().getUNLOCODE())
                    .build();
            canonicalRate.setOrigin(origin);
        }

        if (rate.getLocationTo() != null) {
            CanonicalLocation destination = CanonicalLocation.builder()
                    .unloCode(rate.getLocationTo().getUNLOCODE())
                    .build();
            canonicalRate.setDestination(destination);
        }
        
        if (rate.getPortOfTransshipment() != null) {
            List<CanonicalLocation> transhipments = rate.getPortOfTransshipment().stream()
                    .filter(Objects::nonNull)
                    .map(ts -> CanonicalLocation.builder()
                            .unloCode(ts.getUNLOCODE())
                            .build())
                    .collect(Collectors.toList());
            canonicalRate.setTransshipments(transhipments);
        }

        if (rate.getRateOwner() != null) {
            RateOwner rateOwner = RateOwner.builder()
                    .name(rate.getRateOwner().getName())
                    .alias(rate.getRateOwner().getAlias())
                    .inttraCompanyId(rate.getRateOwner().getInttraCompanyId())
                    .build();
            canonicalRate.setRateOwner(rateOwner);
        }

        if (rate.getCarrier() != null) {
            Carrier carrier = Carrier.builder()
                    .scac(rate.getCarrier().getScac())
                    .inttraCompanyId(rate.getCarrier().getInttraCompanyId())
                    .build();
            canonicalRate.setCarrier(carrier);
        }

        if (rate.getNACCustomer() != null) {
            Customer customer = Customer.builder()
                    .name(rate.getNACCustomer().getName())
                    .inttraCompanyId(rate.getNACCustomer().getInttraCompanyId())
                    .build();
            canonicalRate.setNacCustomer(customer);
        }
        return canonicalRate;
    }

    private List<CanonicalCharge> getCharges(Rate rate) {
        if (rate.getCharges() == null || rate.getCharges().getItem() == null) {
            return Collections.emptyList();
        }
        List<CanonicalCharge> canonicalCharges = rate.getCharges().getItem().stream()
                .map(charge -> CanonicalCharge.builder()
                        .code(charge.getCode())
                        .name(charge.getName())
                        .cost(Money.builder()
                                .amount(charge.getCost())
                                .currency(asString(charge.getCurrencyCode()))
                                .build())
                        .rateBasis(asString(charge.getRateBasis()))
                        .isApplicable(charge.isIsApplicable())
                        .isIncluded(charge.isIsIncluded())
                        .build())
                .collect(Collectors.toList());

        if (rate.getBaseRate() != 0.0 && rate.getBaseRateCurrency() != null) {
            CanonicalCharge baseRate = CanonicalCharge.builder()
                    .cost(Money.builder()
                            .currency((rate.getBaseRateCurrency().name()))
                            .amount(rate.getBaseRate())
                            .build())
                    .code(ChargeCodes.BAS.name())
                    .name(ChargeCodes.BAS.getDescription())
                    .rateBasis(asString(RateBasis.CONTAINER))
                    .isApplicable(true)
                    .build();
            canonicalCharges.removeIf(canonicalCharge -> ChargeCodes.BAS.name().equals(canonicalCharge.getCode()));
            canonicalCharges.add(baseRate);
        }
        return canonicalCharges;
    }

    private static String asString(Enum<?> enm) {
        return Objects.toString(enm, null);
    }
}

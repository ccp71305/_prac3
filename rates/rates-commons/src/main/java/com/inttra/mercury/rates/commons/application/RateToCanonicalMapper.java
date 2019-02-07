package com.inttra.mercury.rates.commons.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.api.v1.CommodityCategoryType;
import com.inttra.mercury.rates.commons.api.v1.Location;
import com.inttra.mercury.rates.commons.api.v1.NetworkParticipant;
import com.inttra.mercury.rates.commons.api.v1.Rate;
import com.inttra.mercury.rates.commons.api.v1.RateBasis;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.Carrier;
import com.inttra.mercury.rates.commons.domain.model.ChargeRateBasis;
import com.inttra.mercury.rates.commons.domain.model.Customer;
import com.inttra.mercury.rates.commons.domain.model.Money;
import com.inttra.mercury.rates.commons.domain.model.Percentage;
import com.inttra.mercury.rates.commons.domain.model.RateOwner;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;
import com.inttra.mercury.rates.commons.infrastructure.CompanyToIdLookup;
import com.inttra.mercury.rates.commons.infrastructure.EvergreenTradeLaneDescriptionService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Singleton
public class RateToCanonicalMapper implements Function<Rate, CanonicalRate> {
    private final CompanyToIdLookup companyToIdLookup;
    private final EvergreenTradeLaneDescriptionService aliasService;

    @Inject
    public RateToCanonicalMapper(@CarrierBindings.EvergreenSpecific CompanyToIdLookup companyToIdLookup,
                                 EvergreenTradeLaneDescriptionService aliasService) {
        this.companyToIdLookup = companyToIdLookup;
        this.aliasService = aliasService;
    }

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
                .contractNumber(rate.getContractNumber())
                .tradeLane(rate.getTradeLaneName())
                .tradeLaneDescription(tradeLaneDescriptionFrom(rate.getTradeLaneName()))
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

        canonicalRate.setRouting(routing(rate));

        if (rate.getPortOfTransshipment() != null) {
            List<CanonicalLocation> transhipments = rate.getPortOfTransshipment().stream()
                    .filter(Objects::nonNull)
                    .map(ts -> CanonicalLocation.builder()
                            .unloCode(ts.getUNLOCODE())
                            .build())
                    .collect(Collectors.toList());
            canonicalRate.setTransshipments(transhipments);
        }

        NetworkParticipant providedRateOwner = rate.getRateOwner();
        if (providedRateOwner != null) {
            RateOwner rateOwner = RateOwner.builder()
                    .name(providedRateOwner.getName())
                    .alias(providedRateOwner.getAlias())
                    .build();

            Optional<Integer> companyIdByName = companyToIdLookup.lookupCompanyId(providedRateOwner.getName());
            if (companyIdByName.isPresent()) {
                companyIdByName.ifPresent(rateOwner::setInttraCompanyId);
            } else {
                companyToIdLookup.lookupCompanyId(providedRateOwner.getAlias())
                        .ifPresent(rateOwner::setInttraCompanyId);
            }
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
                    .alias(rate.getNACCustomer().getAlias())
                    .build();
            canonicalRate.setNacCustomer(customer);
        }
        return canonicalRate;
    }

    private List<CanonicalLocation> routing(Rate rate) {
        List<CanonicalLocation> routing = new ArrayList<>();

        Location locationFrom = rate.getLocationFrom();
        Location portOfLoad = rate.getPortOfLoad();
        if (locationFrom != null && portOfLoad != null
                && !Objects.equals(locationFrom.getUNLOCODE(), portOfLoad.getUNLOCODE())) {
            routing.add(CanonicalLocation.builder()
                    .unloCode(portOfLoad.getUNLOCODE())
                    .build());
        }

        Location locationTo = rate.getLocationTo();
        Location portOfDischarge = rate.getPortOfDischarge();
        if (locationTo != null && portOfDischarge != null
                && !Objects.equals(locationTo.getUNLOCODE(), portOfDischarge.getUNLOCODE())) {
            routing.add(CanonicalLocation.builder()
                    .unloCode(portOfDischarge.getUNLOCODE())
                    .build());
        }

        return routing;
    }

    private List<CanonicalCharge> getCharges(Rate rate) {
        if (rate.getCharges() == null || rate.getCharges().getItem() == null) {
            return Collections.emptyList();
        }

        return rate.getCharges().getItem().stream()
                .map(charge -> {
                    CanonicalCharge.CanonicalChargeBuilder builder = CanonicalCharge.builder();
                    if (charge.getCurrencyCode() == null) {
                        if (ChargeRateBasis.PER_OCEAN_FREIGHT.name().equals(asString(charge.getRateBasis()))) {
                            builder.percentage(Percentage.builder()
                                    .percentage(charge.getCost())
                                    .build());
                        }
                    } else {
                        builder.cost(Money.builder()
                                .amount(charge.getCost())
                                .currency(asString(charge.getCurrencyCode()))
                                .build());
                    }
                    return builder
                            .code(charge.getCode())
                            .name(charge.getName())
                            .rateBasis(mapToCanonical(charge.getRateBasis()))
                            .isApplicable(charge.isIsApplicable())
                            .isIncluded(charge.isIsIncluded())
                            .build();
                })
                .collect(Collectors.toList());
    }

    private String mapToCanonical(RateBasis rateBasis) {
        if (rateBasis == null) {
            return null;
        }
        switch (rateBasis) {
            case PER_DOCUMENT:
                return ChargeRateBasis.PER_DOCUMENT.name();
            case PER_CONTAINER:
                return ChargeRateBasis.PER_CONTAINER.name();
            case PER_TON:
                return ChargeRateBasis.PER_TON.name();
            case PER_OCEAN_FREIGHT:
                return ChargeRateBasis.PER_OCEAN_FREIGHT.name();
            default:
                return null;
        }
    }

    private String tradeLaneDescriptionFrom(String tradeLane) {
        return aliasService.getTradeLaneDescription(tradeLane).orElse(tradeLane);
    }

    private static String asString(Enum<?> enm) {
        return Objects.toString(enm, null);
    }
}

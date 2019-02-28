package com.inttra.mercury.rates.commons.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.api.v1.Addon;
import com.inttra.mercury.rates.commons.api.v1.RateBasis;
import com.inttra.mercury.rates.commons.application.aliasing.TradeLaneToDescriptionLookup;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.ChargeCodes;
import com.inttra.mercury.rates.commons.domain.model.ChargeRateBasis;
import com.inttra.mercury.rates.commons.domain.model.Money;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Singleton
public class AddonToCanonicalMapper implements Function<Addon, CanonicalAddon> {
    private final TradeLaneToDescriptionLookup descriptionLookup;

    @Inject
    public AddonToCanonicalMapper(@CarrierBindings.EvergreenSpecific TradeLaneToDescriptionLookup descriptionLookup) {
        this.descriptionLookup = descriptionLookup;
    }

    @Override
    public CanonicalAddon apply(Addon addon) {
        List<CanonicalCharge> canonicalCharges = getCharges(addon);
        CanonicalAddon canonicalAddon = CanonicalAddon.builder()
                .effectiveFrom(addon.getEffectiveFrom())
                .effectiveUntil(addon.getEffectiveUntil())
                .tradeLane(addon.getTradeLane())
                .tradeLaneDescription(tradeLaneDescriptionFrom(addon.getTradeLane()))
                .serviceMode(asString(addon.getServiceModeLocation()))
                .serviceName(addon.getServiceName())
                .transMode(asString(addon.getTransMode()))
                .containerType(addon.getContainerType())
                .charges(canonicalCharges)
                .comments(addon.getComments())
                .build();

        if (addon.getAddOnLocation() != null) {
            CanonicalLocation origin = CanonicalLocation.builder()
                    .unloCode(addon.getAddOnLocation().getUNLOCODE())
                    .build();
            canonicalAddon.setAddOnLocation(origin);
        }

        if (addon.getPortLocation() != null) {
            CanonicalLocation destination = CanonicalLocation.builder()
                    .unloCode(addon.getPortLocation().getUNLOCODE())
                    .build();
            canonicalAddon.setPortLocation(destination);
        }

        return canonicalAddon;
    }

    private List<CanonicalCharge> getCharges(Addon addon) {
        CanonicalCharge addonBaseCharge = null;
        if (addon.getCost() != 0 && addon.getCurrency() != null) {
            addonBaseCharge = CanonicalCharge.builder()
                    .rateBasis(RateBasis.PER_CONTAINER.name())
                    .code(ChargeCodes.BAS.getChargeCode())
                    .cost(Money.builder()
                            .amount(addon.getCost())
                            .currency(addon.getCurrency().name())
                            .build())
                    .isIncluded(false)
                    .isApplicable(true)
                    .build();
        }
        if (addon.getCharges() == null || addon.getCharges().getItem() == null) {
            return addonBaseCharge == null ? Collections.emptyList() : Collections.singletonList(addonBaseCharge);
        }

        List<CanonicalCharge> canonicalCharges = addon.getCharges().getItem().stream()
                .map(charge -> CanonicalCharge.builder()
                        .code(charge.getCode())
                        .name(charge.getName())
                        .cost(Money.builder()
                                .amount(charge.getCost())
                                .currency(asString(charge.getCurrencyCode()))
                                .build())
                        .rateBasis(mapToCanonical(charge.getRateBasis()))
                        .isApplicable(charge.isIsApplicable())
                        .isIncluded(charge.isIsIncluded())
                        .build())
                .collect(Collectors.toList());
        if (addonBaseCharge != null) {
            canonicalCharges.add(addonBaseCharge);
        }
        return canonicalCharges;
    }

    private String mapToCanonical(RateBasis rateBasis) {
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
        return descriptionLookup.lookupTradeLaneDescription(tradeLane).orElse(tradeLane);
    }

    private static String asString(Enum<?> enm) {
        return Objects.toString(enm, null);
    }
}

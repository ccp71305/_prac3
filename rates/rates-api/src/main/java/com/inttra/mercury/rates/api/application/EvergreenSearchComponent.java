package com.inttra.mercury.rates.api.application;

import com.google.common.collect.Lists;
import com.inttra.mercury.rates.commons.api.v1.ServiceModeLocationType;
import com.inttra.mercury.rates.commons.application.EffectiveDateRangeOverlap;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.EffectiveDateRange;
import com.inttra.mercury.rates.commons.domain.model.MoveType;
import com.inttra.mercury.rates.commons.domain.model.TransportMode;
import com.inttra.mercury.rates.commons.infrastructure.AddonRepository;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.commons.infrastructure.RateRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isEmpty;
import static org.apache.commons.lang3.StringUtils.isNotBlank;
import static org.apache.commons.lang3.StringUtils.isNotEmpty;

@Slf4j
@Singleton
public class EvergreenSearchComponent {
    private final RateRepository rateRepository;
    private final AddonRepository addonRepository;
    private final RatePlusAddonChargeCombinator chargeCombinator;
    private final EffectiveDateRangeOverlap rangeOverlap;

    @Inject
    public EvergreenSearchComponent(AddonRepository addonRepository,
                                    RateRepository rateRepository,
                                    RatePlusAddonChargeCombinator chargeCombinator,
                                    EffectiveDateRangeOverlap rangeOverlap) {
        this.addonRepository = addonRepository;
        this.rateRepository = rateRepository;
        this.chargeCombinator = chargeCombinator;
        this.rangeOverlap = rangeOverlap;
    }

    public List<CanonicalRate> findEvergreenRates(RateOwnerContext context, String origin, String destination, LocalDate sinceDate) {
        List<CanonicalAddon> leftAddons = addonRepository.findLandUnexpired(origin, sinceDate);
        List<CanonicalAddon> rightAddons = addonRepository.findLandUnexpired(destination, sinceDate);
        List<CanonicalRate> rates = new ArrayList<>();

        if (leftAddons.isEmpty() && rightAddons.isEmpty()) {
            return Collections.emptyList();
        }

        if (leftAddons.isEmpty()) {
            CanonicalAddon fakeAddon = CanonicalAddon.builder()
                    .effectiveFrom(sinceDate)
                    .effectiveUntil(LocalDate.MAX)
                    .serviceMode(ServiceModeLocationType.PORT.name())
                    .addOnLocation(CanonicalLocation.builder().unloCode(origin).build())
                    .portLocation(CanonicalLocation.builder().unloCode(origin).build())
                    .charges(Collections.emptyList())

                    .build();
            leftAddons.add(fakeAddon);
        }

        if (rightAddons.isEmpty()) {
            CanonicalAddon fakeAddon = CanonicalAddon.builder()
                    .effectiveFrom(sinceDate)
                    .effectiveUntil(LocalDate.MAX)
                    .serviceMode(ServiceModeLocationType.PORT.name())
                    .addOnLocation(CanonicalLocation.builder().unloCode(destination).build())
                    .portLocation(CanonicalLocation.builder().unloCode(destination).build())
                    .charges(Collections.emptyList())

                    .build();
            rightAddons.add(fakeAddon);
        }

        for (CanonicalAddon leftAddon : leftAddons) {
            for (CanonicalAddon rightAddon : rightAddons) {
                Optional<EffectiveDateRange> intersectionDateRange = addonIntersectionDateRange(leftAddon, rightAddon);

                if (intersectionDateRange.isPresent()) {
                    List<CanonicalRate> unexpiredRates = rateRepository.findEvergreenUnexpired(context,
                            leftAddon.getPortLocation().getUnloCode(),
                            rightAddon.getPortLocation().getUnloCode(),
                            intersectionDateRange.get().getEffectiveFrom());

                    for (CanonicalRate rate : unexpiredRates) {
                        Optional<CanonicalRate> combinedRate = tryToCombineRateAndAddons(leftAddon, rate, rightAddon);
                        combinedRate.ifPresent(rates::add);
                    }
                }
            }
        }

        return rates;
    }

    private Optional<EffectiveDateRange> addonIntersectionDateRange(CanonicalAddon leftAddon, CanonicalAddon rightAddon) {
        if (tradeLaneAndContainerTypeCheck(leftAddon, rightAddon)) {
            return rangeOverlap.getOverlapRange(leftAddon, rightAddon);
        }

        return Optional.empty();
    }

    private Optional<CanonicalRate> tryToCombineRateAndAddons(CanonicalAddon leftAddon, CanonicalRate rate, CanonicalAddon rightAddon) {
        if (!match(leftAddon.getTradeLane(), rightAddon.getTradeLane(), rate.getTradeLane())
                || !match(leftAddon.getContainerType(), rightAddon.getContainerType(), rate.getContainerType())) {
            return Optional.empty();
        }

        Optional<EffectiveDateRange> range = rangeOverlap.getOverlapRange(leftAddon, rate, rightAddon);
        if (!range.isPresent()) {
            return Optional.empty();
        }

        List<CanonicalCharge> rateCharges = chargeCombinator.combineCharges(rate, leftAddon, rightAddon);
        rate.setCharges(rateCharges);

        Optional<MoveType> moveType = getMoveType(leftAddon.getServiceMode(), rightAddon.getServiceMode());
        rate.setMoveType(moveType.map(Enum::name).orElse(null));
        rate.setMoveTypeDescription(moveType.map(MoveType::getDescription).orElse(null));

        rate.setRouting(getRouting(leftAddon, rate, rightAddon));
        rate.setOrigin(isFake(leftAddon) ? rate.getOrigin() : leftAddon.getAddOnLocation());
        rate.setDestination(isFake(rightAddon) ? rate.getDestination() : rightAddon.getAddOnLocation());
        rate.setEffectiveFrom(range.get().getEffectiveFrom());
        rate.setEffectiveUntil(range.get().getEffectiveUntil());
        setTransportModes(leftAddon, rate, rightAddon);

        if (!isFake(leftAddon)) {
            rate.addAuditMetaData("leftAddon", leftAddon);
        }
        if (!isFake(rightAddon)) {
            rate.addAuditMetaData("rightAddon", rightAddon);
        }

        return Optional.of(rate);
    }

    private List<CanonicalLocation> getRouting(CanonicalAddon leftAddon, CanonicalRate rate, CanonicalAddon rightAddon) {
        List<CanonicalLocation> routing = Lists.newArrayList();
        if (isFake(leftAddon)) {
            routing.add(rate.getDestination());
        } else if (isFake(rightAddon)) {
            routing.add(rate.getOrigin());
        } else {
            routing.add(rate.getOrigin());
            routing.add(rate.getDestination());
        }
        return routing;
    }

    private boolean isFake(CanonicalAddon addon) {
        return addon.getEffectiveUntil().equals(LocalDate.MAX) && addon.getAddOnLocation().getLocationId() == 0;
    }

    private void setTransportModes(CanonicalAddon leftAddon, CanonicalRate rate, CanonicalAddon rightAddon) {
        if (isNotBlank(leftAddon.getTransMode())) {
            TransportMode transportModeLeft = TransportMode.valueOf(leftAddon.getTransMode());
            rate.setOriginTransportMode(transportModeLeft.name());
            rate.setOriginTransportModeCode(transportModeLeft.getCode());
        }
        if (isNotBlank(rightAddon.getTransMode())) {
            TransportMode transportModeRight = TransportMode.valueOf(rightAddon.getTransMode());
            rate.setDestinationTransportMode(transportModeRight.name());
            rate.setDestinationTransportModeCode(transportModeRight.getCode());
        }
    }

    private Optional<MoveType> getMoveType(String serviceMode1, String serviceMode2) {
        try {
            String value1 = ServiceModeLocationType.valueOf(serviceMode1).name();
            String value2 = ServiceModeLocationType.valueOf(serviceMode2).name();
            return Optional.of(MoveType.valueOf(value1 + "_TO_" + value2));
        } catch (Exception e) {
            log.error("Cannot get move type from service modes: '" + serviceMode1 + "' and '" + serviceMode2 + "'");
            return Optional.empty();
        }
    }

    private static boolean tradeLaneAndContainerTypeCheck(CanonicalAddon leftAddon, CanonicalAddon rightAddon) {
        if (!StringUtils.isEmpty(leftAddon.getTradeLane()) && !StringUtils.isEmpty(rightAddon.getTradeLane())
                && !leftAddon.getTradeLane().equalsIgnoreCase(rightAddon.getTradeLane())) {
            return false;
        }

        if (!StringUtils.isEmpty(leftAddon.getContainerType()) && !StringUtils.isEmpty(rightAddon.getContainerType())
                && !leftAddon.getContainerType().equalsIgnoreCase(rightAddon.getContainerType())) {
            return false;
        }

        return true;
    }

    private static boolean match(String leftAddonField, String rightAddonField, String rateField) {
        if (isEmpty(leftAddonField) && isNotEmpty(rightAddonField)) {
            return rightAddonField.equalsIgnoreCase(rateField);
        }
        if (isNotEmpty(leftAddonField) && isEmpty(rightAddonField)) {
            return leftAddonField.equalsIgnoreCase(rateField);
        }
        if (isNotEmpty(leftAddonField) && isNotEmpty(rightAddonField)) {
            return leftAddonField.equalsIgnoreCase(rateField) && rightAddonField.equalsIgnoreCase(rateField);
        }
        return false;
    }
}

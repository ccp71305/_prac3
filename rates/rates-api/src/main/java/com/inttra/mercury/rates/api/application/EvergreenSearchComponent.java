package com.inttra.mercury.rates.api.application;

import com.inttra.mercury.rates.commons.api.v1.ServiceModeLocationType;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.MoveType;
import com.inttra.mercury.rates.commons.infrastructure.AddonRepository;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.commons.infrastructure.RateRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class EvergreenSearchComponent {
    private final RateRepository rateRepository;
    private final AddonRepository addonRepository;

    @Inject
    public EvergreenSearchComponent(AddonRepository addonRepository, RateRepository rateRepository) {
        this.addonRepository = addonRepository;
        this.rateRepository = rateRepository;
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
                Pair<LocalDate, LocalDate> effectivePeriod = isApplicable(leftAddon, rightAddon);

                if (effectivePeriod != null) {
                    List<CanonicalRate> unexpiredRates = rateRepository.findEvergreenUnexpired(context,
                            leftAddon.getPortLocation().getUnloCode(), rightAddon.getPortLocation().getUnloCode(),
                            effectivePeriod.getLeft());

                    for (CanonicalRate rate : unexpiredRates) {
                        Optional<CanonicalRate> combinedRate = tryToCombineRateAndAddons(leftAddon, rate, rightAddon, effectivePeriod);
                        combinedRate.ifPresent(rates::add);
                    }
                }
            }
        }

        return rates;
    }

    private Pair<LocalDate, LocalDate> isApplicable(CanonicalAddon leftAddon, CanonicalAddon rightAddon) {
        if (addonsIntersection(leftAddon, rightAddon)) {
            return Pair.of(maxDate(leftAddon.getEffectiveFrom(), rightAddon.getEffectiveFrom()),
                    minDate(leftAddon.getEffectiveUntil(), rightAddon.getEffectiveUntil()));
        }

        return null;
    }

    private static LocalDate maxDate(LocalDate leftDate, LocalDate rightDate) {
        return leftDate.compareTo(rightDate) >= 0 ? leftDate : rightDate;
    }

    private static LocalDate minDate(LocalDate leftDate, LocalDate rightDate) {
        return leftDate.compareTo(rightDate) <= 0 ? leftDate : rightDate;
    }

    private Optional<CanonicalRate> tryToCombineRateAndAddons(CanonicalAddon leftAddon, CanonicalRate rate, CanonicalAddon rightAddon,
                                                              Pair<LocalDate, LocalDate> effectivePeriod) {
        if (!compareTwoStringsWithThirdIgnoreIfEmpty(leftAddon.getTradeLane(), rightAddon.getTradeLane(), rate.getTradeLane())
                || !compareTwoStringsWithThirdIgnoreIfEmpty(leftAddon.getContainerType(), rightAddon.getContainerType(),
                rate.getContainerType())) {
            return Optional.empty();
        }

        Optional<MoveType> moveType = getMoveType(leftAddon.getServiceMode(), rightAddon.getServiceMode());
        rate.getCharges().addAll(leftAddon.getCharges());
        rate.getCharges().addAll(rightAddon.getCharges());
        rate.setMoveType(moveType.map(Enum::name).orElse(null));
        rate.setMoveTypeDescription(moveType.map(MoveType::getDescription).orElse(null));
        rate.setOrigin(leftAddon.getAddOnLocation());
        rate.setDestination(rightAddon.getAddOnLocation());
        rate.setEffectiveFrom(effectivePeriod.getLeft());
        rate.setEffectiveUntil(effectivePeriod.getRight());

        return Optional.of(rate);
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

    private static boolean addonsIntersection(CanonicalAddon leftAddon, CanonicalAddon rightAddon) {
        if (!StringUtils.isEmpty(leftAddon.getTradeLane()) && !StringUtils.isEmpty(rightAddon.getTradeLane())
                && !leftAddon.getTradeLane().equals(rightAddon.getTradeLane())) {
            return false;
        }

        if (!StringUtils.isEmpty(leftAddon.getContainerType()) && !StringUtils.isEmpty(rightAddon.getContainerType())
                && !leftAddon.getContainerType().equals(rightAddon.getContainerType())) {
            return false;
        }

        if (leftAddon.getEffectiveFrom().compareTo(rightAddon.getEffectiveUntil()) > 0
                && leftAddon.getEffectiveUntil().compareTo(rightAddon.getEffectiveFrom()) < 0) {
            return false;
        }

        return true;
    }

    private static boolean compareTwoStringsWithThirdIgnoreIfEmpty(String first, String second, String third) {
        if (StringUtils.isEmpty(first) && StringUtils.isEmpty(second)) {
            return false;
        }

        if (StringUtils.isEmpty(first)) {
            return second.equals(third);
        }

        if (StringUtils.isEmpty(second)) {
            return first.equals(third);
        }

        return first.equals(third) && second.equals(third);
    }
}

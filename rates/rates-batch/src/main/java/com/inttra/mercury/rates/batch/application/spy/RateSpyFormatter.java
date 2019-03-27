package com.inttra.mercury.rates.batch.application.spy;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.ChargeCodes;
import com.inttra.mercury.rates.commons.domain.model.Money;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Singleton
public final class RateSpyFormatter {
    private static final String DELIMITER = " | ";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public String format(CanonicalRate rate) {
        RateSpyKey key = RateSpyKey.builder()
                .rateOwner(rate.getRateOwner())
                .carrier(rate.getCarrier())
                .origin(rate.getOrigin())
                .destination(rate.getDestination())
                .effectiveFrom(rate.getEffectiveFrom())
                .effectiveUntil(rate.getEffectiveUntil())
                .charges(rate.getCharges())
                .containerType(rate.getContainerType())
                .build();
        return format(key, rate.getRejectionReasons());
    }

    public String format(RateSpyKey key, List<String> rejectionReasons) {
        String formattedKey = formattedKey(key);
        if (rejectionReasons == null || rejectionReasons.isEmpty()) {
            return formattedKey;
        } else {
            return formattedKey + DELIMITER + "reasons: [" + String.join(", ", rejectionReasons) + "]";
        }
    }

    private String formattedKey(RateSpyKey key) {
        StringBuilder stringBuilder = new StringBuilder();
        if (key.getRateOwner() != null) {
            Integer globalParentId = key.getRateOwner().getGlobalParentId();
            if (globalParentId != null) {
                stringBuilder.append(globalParentId);
            } else {
                stringBuilder.append(key.getRateOwner().getName());
            }
            stringBuilder.append("/");
        }
        if (key.getCarrier() != null) {
            stringBuilder.append(key.getCarrier().getScac()).append(DELIMITER);
        }

        if (key.getOrigin() != null || key.getDestination() != null) {
            if (key.getOrigin() != null) {
                stringBuilder.append(key.getOrigin().getUnloCode());
            }
            stringBuilder.append(" > ");
            if (key.getDestination() != null) {
                stringBuilder.append(key.getDestination().getUnloCode());
            }
            stringBuilder.append(DELIMITER);
        }

        if (key.getEffectiveFrom() != null || key.getEffectiveUntil() != null) {
            if (key.getEffectiveFrom() != null) {
                stringBuilder.append(key.getEffectiveFrom().format(FORMATTER));
            }
            stringBuilder.append(" to ");
            if (key.getEffectiveUntil() != null) {
                stringBuilder.append(key.getEffectiveUntil().format(FORMATTER));
            }
            stringBuilder.append(DELIMITER);
        }

        stringBuilder.append(key.getContainerType()).append("=");
        if (key.getCharges() != null) {
            stringBuilder.append(key.getCharges().stream()
                    .filter(charge -> ChargeCodes.isBaseCharge(charge.getCode()))
                    .findFirst()
                    .map(CanonicalCharge::getCost)
                    .map(Money::getAmount)
                    .orElse(0.0));
        }
        return stringBuilder.toString();
    }
}

package com.inttra.mercury.rates.batch.application;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.SpyFormater;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.ChargeCodes;
import com.inttra.mercury.rates.commons.domain.model.Money;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Singleton
public class AddonSpyFormater implements SpyFormater<CanonicalAddon> {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public String formatItem(String originalFileName, CanonicalAddon item) {
        List<String> rejectionReasons = item.getRejectionReasons();
        if (rejectionReasons == null || rejectionReasons.isEmpty()) {
            return logKey(originalFileName, item);
        } else {
            return logKey(originalFileName, item) + ", reasons: [" + String.join(", ", rejectionReasons) + "]";
        }
    }

    private String logKey(String originalFileName, CanonicalAddon canonicalAddon) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(originalFileName).append(", ");
        if (canonicalAddon.getAddOnLocation() != null) {
            stringBuilder.append(canonicalAddon.getAddOnLocation().getUnloCode()).append(" > ");
        }
        if (canonicalAddon.getPortLocation() != null) {
            stringBuilder.append(canonicalAddon.getPortLocation().getUnloCode()).append(", ");
        }
        if (canonicalAddon.getEffectiveFrom() != null) {
            stringBuilder.append(canonicalAddon.getEffectiveFrom().format(FORMATTER)).append(" to ");
        }
        if (canonicalAddon.getEffectiveUntil() != null) {
            stringBuilder.append(canonicalAddon.getEffectiveUntil().format(FORMATTER))
                    .append(" ")
                    .append(canonicalAddon.getContainerType())
                    .append("=");
        }
        if (canonicalAddon.getCharges() != null) {
            stringBuilder.append(canonicalAddon.getCharges().stream()
                    .filter(charge -> ChargeCodes.isBaseCharge(charge.getCode()))
                    .findFirst()
                    .map(CanonicalCharge::getCost)
                    .map(Money::getAmount)
                    .orElse(0.0));
        }
        return stringBuilder.toString();
    }
}

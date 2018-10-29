package com.inttra.mercury.rates.batch.infrastructure.logging;

import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.Money;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static com.inttra.mercury.rates.commons.domain.model.ChargeCodes.BAS;

public class InMemorySpy implements Spy {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final List<String> messages = new ArrayList<>();

    @Override
    public void obtainInfoData(String message) {
        messages.add(message);
    }

    @Override
    public void obtainDebugData(String message) {
        messages.add(message);
    }

    @Override
    public void obtainWarnData(String message) {
        messages.add(message);
    }
    
    @Override
    public void obtainErrorData(String message) {
        messages.add(message);
    }

    @Override
    public void obtainErrorData(String message, Exception ex) {
        messages.add(message + " with exception: " + ex);
    }

    @Override
    public List<String> getData() {
        return messages;
    }

    @Override
    public String formatReportItem(CanonicalRate canonicalRate) {
        List<String> rejectionReasons = canonicalRate.getRejectionReasons();
        if (rejectionReasons == null || rejectionReasons.isEmpty()) {
            return logKey(canonicalRate);
        } else {
            return logKey(canonicalRate) + ", reasons: [" + String.join(", ", rejectionReasons) + "]";
        }
    }

    private String logKey(CanonicalRate canonicalRate) {
        StringBuilder stringBuilder = new StringBuilder();
        if (canonicalRate.getRateOwner() != null) {
            Integer globalParentId = canonicalRate.getRateOwner().getGlobalParentId();
            if (globalParentId != null) {
                stringBuilder.append(globalParentId);
            } else {
                stringBuilder.append(canonicalRate.getRateOwner().getName());
            }
            stringBuilder.append("/");
        }
        if (canonicalRate.getCarrier() != null) {
            stringBuilder.append(canonicalRate.getCarrier().getScac()).append(", ");
        }
        if (canonicalRate.getOrigin() != null) {
            stringBuilder.append(canonicalRate.getOrigin().getUnloCode()).append(" > ");
        }
        if (canonicalRate.getDestination() != null) {
            stringBuilder.append(canonicalRate.getDestination().getUnloCode()).append(", ");
        }
        if (canonicalRate.getEffectiveFrom() != null) {
            stringBuilder.append(canonicalRate.getEffectiveFrom().format(FORMATTER)).append(" to ");
        }
        if (canonicalRate.getEffectiveUntil() != null) {
            stringBuilder.append(canonicalRate.getEffectiveUntil().format(FORMATTER))
                    .append(" ")
                    .append(canonicalRate.getContainerType())
                    .append("=");
        }
        if (canonicalRate.getCharges() != null) {
            stringBuilder.append(canonicalRate.getCharges().stream()
                    .filter(charge -> BAS.name().equals(charge.getCode()))
                    .findFirst()
                    .map(CanonicalCharge::getCost)
                    .map(Money::getAmount)
                    .orElse(0.0));
        }
        return stringBuilder.toString();
    }
}

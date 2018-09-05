package com.inttra.mercury.cfast.dashboards.util;

import lombok.Value;

import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isNotBlank;

@Value
public final class TradeLane {
    private static final String SEP = "-";
    public static final String CORRECT = "((AF|AS|EU|OC|NA|SA)" + SEP + "(AF|AS|EU|OC|NA|SA))";
    public static final String EMPTY_OR_CORRECT = CORRECT + "?";

    private final Continent origin;
    private final Continent destination;

    public static Optional<TradeLane> of(String tradeLane) {
        if (isNotBlank(tradeLane) && tradeLane.matches(EMPTY_OR_CORRECT)) {
            String[] split = tradeLane.split(SEP);
            TradeLane tradeLaneObj = new TradeLane(Continent.valueOf(split[0]), Continent.valueOf(split[1]));
            return Optional.of(tradeLaneObj);
        }
        return Optional.empty();
    }

    @Override
    public String toString() {
        return origin + "-" + destination;
    }
}

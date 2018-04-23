package com.inttra.mercury.cfast.dashboards.util;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class TradeLane {
    private static final String KEY_SEPARATOR = "-";
    private static final String TITLE_SEPARATOR = " - ";
    private static final String INTRA_PREFIX = "Intra-";

    private final String key;
    private final String title;

    public static TradeLane createFrom(Continent origin, Continent destination) {
        String title = origin == destination ?
                INTRA_PREFIX + origin.getTitle() : origin.getTitle() + TITLE_SEPARATOR + destination.getTitle();
        return TradeLane.builder()
                .key(origin.name() + KEY_SEPARATOR + destination.name())
                .title(title)
                .build();
    }
}

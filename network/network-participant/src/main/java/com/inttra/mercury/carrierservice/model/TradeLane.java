package com.inttra.mercury.carrierservice.model;

import lombok.Getter;

/**
 * Represents trade lane as pair of continents - origin and destination.
 * Continent ISO codes are used to create key as pair AF-EU.
 * Continent names compose title of trade lane, like "Africa - Europe".
 */
@Getter
public class TradeLane {
    public static final String KEY_SEPARATOR = "-";
    public static final String TITLE_SEPARATOR = " - ";
    public static final String INTRA_PREFIX = "Intra-";

    private final String key;
    private final String title;

    public TradeLane(Continent origin, Continent destination) {
        key = origin.name() + KEY_SEPARATOR + destination.name();
        if (origin == destination) {
            title = INTRA_PREFIX + origin.getTitle();
        } else {
            title = origin.getTitle() + TITLE_SEPARATOR + destination.getTitle();
        }
    }
}

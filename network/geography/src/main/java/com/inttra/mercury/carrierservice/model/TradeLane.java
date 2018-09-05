package com.inttra.mercury.carrierservice.model;

import com.inttra.mercury.geography.model.Continent;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.regex.Pattern;

/**
 * Represents trade lane as pair of continents - origin and destination.
 * Continent ISO codes are used to create key as pair AF-EU.
 * Continent names compose title of trade lane, like "Africa - Europe".
 */
@Getter
@EqualsAndHashCode(of = "key")
public class TradeLane {
    public static final String KEY_SEPARATOR = "-";
    public static final String TITLE_SEPARATOR = " - ";
    public static final String INTRA_PREFIX = "Intra-";
    public static final String TRADELANE_OR_EMPTY = "((AF|AS|EU|OC|NA|SA)-(AF|AS|EU|OC|NA|SA))?";
    public static final String VALIDATION_MESSAGE = "is invalid, should consist of 2 continent codes separated by dash: AF-EU";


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

    public static Continent getOrigin(String tradeLaneKey) {
        return getContinentByPosition(tradeLaneKey, 0);
    }

    public static Continent getDestination(String tradeLaneKey) {
        return getContinentByPosition(tradeLaneKey, 1);
    }

    private static Continent getContinentByPosition(String tradeLaneKey, int position) {
        if (!Pattern.matches(TRADELANE_OR_EMPTY, tradeLaneKey)) {
            return null;
        }
        String originContinentCode = tradeLaneKey.split(KEY_SEPARATOR)[position];
        return Continent.valueOf(originContinentCode);
    }
}

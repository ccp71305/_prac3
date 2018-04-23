package com.inttra.mercury.cfast.dashboards.util;

/**
 * Represents ISO Continent Codes and continent title
 */
public enum Continent {
    AF("Africa"),
    OC("Australia / Oceania"),
    EU("Europe"),
    NA("North America"),
    SA("South America"),
    AS("Asia");

    private final String title;

    Continent(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}

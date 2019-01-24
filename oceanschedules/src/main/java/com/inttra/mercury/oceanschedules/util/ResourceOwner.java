package com.inttra.mercury.oceanschedules.util;

/**
 * holds api resource owner name values format: networkParticipantName(scac)
 *
 */
public enum ResourceOwner {

    INTTRA("inttra"),
    HAMBURG_SUD("sudu"),
    ALIANCA("anrm"),
    CCNI("ccnr"),
    WECC_LINES("wecc"),
    SPIL("spnu"),
    MARFRET("mfus"),
    UNKNOWN("unknown");

    private final String owner;

    private ResourceOwner(String owner) {
        this.owner = owner;
    }

    public String getOwner() {
        return owner;
    }
}

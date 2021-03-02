package com.inttra.mercury.vas.model.hapaglloyd.constants;

/**
 * The desired language for the response texts. If desired language not available for a certain VAS, HL will respond in English.
 */
public enum Language {
    ENGLISH("ENGLISH"),

    GERMAN("GERMAN"),

    SPANISH("SPANISH"),

    FRENCH("FRENCH"),

    PORTUGESE("PORTUGESE"),

    TURKISH("TURKISH"),

    CHINESE("CHINESE"),

    KOREAN("KOREAN"),

    JAPANESE("JAPANESE"),

    ARABIC("ARABIC");

    private String value;

    Language(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    public static Language fromValue(String text) {
        for (Language b : Language.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}

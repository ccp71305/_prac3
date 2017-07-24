package com.inttra.mercury.oceanschedules.util;

/**
 * holds values for special characters used in string manipulation
 *
 */
public enum SpecialCharacter {

    UNDERSCORE("_");

    private final String character;

    private SpecialCharacter(String character) {
        this.character = character;
    }

    public String getCharacter() {
        return character;
    }
}

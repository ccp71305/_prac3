package com.inttra.mercury.oceanschedules.util;

/**
 * Carrier scac code identifiers
 *
 */
public enum ScacCode {

    SCAC1001("SCAC1001"),
    SCAC1002("SCAC1002"),
    SCAC1003("SCAC1003"),
    SCAC1004("SCAC1004"),
    SCAC1005("SCAC1005"),
    SCAC1006("SCAC1006"),
    SCAC1007("SCAC1007"),
    SCAC1008("SCAC1008"),
    SCAC1009("SCAC1009"),
    SCAC1010("SCAC1010"),
    SCAC1011("SCAC1011"),
    SCAC1012("SCAC1012"),
    SCAC1013("SCAC1013"),
    SCAC1014("SCAC1014"),
    SCAC1015("SCAC1015"),
    SCAC1016("SCAC1016"),
    SCAC1017("SCAC1017"),
    SCAC1018("SCAC1018"),
    SCAC1019("SCAC1019"),
    SCAC1020("SCAC1020");

    private final String code;

    private ScacCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}

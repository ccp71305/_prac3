package com.inttra.mercury.booking.model.INTTRACommon.Types;

import java.util.Arrays;

// Todo: This needs to be reviewed.
public enum PackageTypeCodeType {
    StandardName,
    ShortName,
    EDI,
    X12,
    Xml,
    IMO;

    public static PackageTypeCodeType fetchValue(String constant) {
        return Arrays.stream(PackageTypeCodeType.values())
                .filter(e -> e.name().equals(constant))
                .findFirst()
                .orElse(null);
    }


}

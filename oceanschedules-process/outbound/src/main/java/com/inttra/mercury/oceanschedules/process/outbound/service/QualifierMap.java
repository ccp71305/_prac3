package com.inttra.mercury.oceanschedules.process.outbound.service;

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;

public class QualifierMap {
    private static final ImmutableMap<String,String> canonicalPortTypeToEdifactQualifier = ImmutableMap.<String, String>builder()
        .put("Place of Delivery".toLowerCase(), "7")
        .put("Port of Load".toLowerCase(), "9")
        .put("Place of Receipt".toLowerCase(), "88")
        .put("Port of Discharge".toLowerCase(), "11")
        .build();

    public static String getEdifactLocationQualifier(String portType) {
        if (Strings.isNullOrEmpty(portType)) {
            return null;
        }
        return canonicalPortTypeToEdifactQualifier.get(portType.toLowerCase());
    }

    public static String getEdifactDepartureDateQualifier(Boolean actualDepartureDateIndicator) {
        if (actualDepartureDateIndicator == null || !actualDepartureDateIndicator) {
            return "133";
        }
        return "186";
    }

    public static String getEdifactArrivalDateQualifier(Boolean actualArrivalDateIndicator) {
        if (actualArrivalDateIndicator == null || !actualArrivalDateIndicator) {
            return "132";
        }
        return "176";
    }
}
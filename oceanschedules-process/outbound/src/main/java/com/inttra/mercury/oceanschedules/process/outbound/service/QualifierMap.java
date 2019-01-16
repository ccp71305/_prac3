package com.inttra.mercury.oceanschedules.process.outbound.service;

import com.google.common.base.Strings;

import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class QualifierMap {
    private static final Map<String, String> canonicalPortTypeToEdifactQualifier = Stream.of(new String[][] {
            { "Place of Delivery".toLowerCase(), "7" },
            { "Port of Load".toLowerCase(), "9"},
            { "Place of Receipt".toLowerCase(), "88"},
            { "Port of Discharge".toLowerCase(), "11"}
    }).collect(Collectors.collectingAndThen(
            Collectors.toMap(data -> data[0], data -> data[1]),
            Collections::unmodifiableMap));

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
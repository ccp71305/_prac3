package com.inttra.mercury.registration.model;

import com.google.common.base.Strings;

public enum RegistrationFetchType {
    ALL,
    OPEN,
    ASSIGNED,
    UNASSIGNED,
    TERMINAL;

    public static RegistrationFetchType fromString(String registrationFetchType) {
        RegistrationFetchType tempRegFetchType = RegistrationFetchType
                .valueOf(!Strings.isNullOrEmpty(registrationFetchType) ? registrationFetchType.toUpperCase() : null);

        if(tempRegFetchType == null) {
            throw new IllegalArgumentException("Invalid Registration FetchType: " + registrationFetchType);
        }

        return tempRegFetchType;
    }
}

package com.inttra.mercury.networkparticipant.model;

import com.google.common.base.Strings;

import java.util.Arrays;
import java.util.stream.Collectors;

public enum IdentifierType {
    NetworkParticipantId,
    EdiId,
    InttraCompanyId,
    GlobalId,
    FtpId;

    public static void validateIdentifierValue(IdentifierType identifierType, String identifierValue) {
        if(identifierType == null) {
            throw new IllegalArgumentException("Invalid IdentifierType, accepted value: " + Arrays.stream(IdentifierType.values()).map(Enum::name).collect(Collectors.joining(", ")));
        }

        switch (identifierType) {
            case NetworkParticipantId:
                validateNetworkParticipantId(identifierValue);
                break;

            case EdiId:
                validateEdiId(identifierValue);
                    break;

            case InttraCompanyId:
                validateInttraCompanyId(identifierValue);
                break;

            case GlobalId:
                validateGlobalId(identifierValue);
                break;

            case FtpId:
                validateFtpId(identifierValue);
                break;

            default:
                throw new IllegalArgumentException("Invalid IdentifierType, accepted value: " + Arrays.stream(IdentifierType.values()).map(Enum::name).collect(Collectors.joining(", ")));
        }
    }

    private static void validateEdiId(String identifierValue) {
        if(Strings.isNullOrEmpty(identifierValue)) {
            throw new IllegalArgumentException("Invalid value for EdiId");
        }
    }
    private static void validateFtpId(String identifierValue) {
        if(Strings.isNullOrEmpty(identifierValue)) {
            throw new IllegalArgumentException("Empty/Null value not allowed for FTPId");
        }
    }
    private static void validateNetworkParticipantId(String identifierValue) {
        try {
            validateNumericValue(identifierValue);
        }
        catch (Exception nfe) {
            throw new IllegalArgumentException("Invalid value for NetworkParticipantId");
        }
    }

    private static void validateInttraCompanyId(String identifierValue) {
        try {
            validateNumericValue(identifierValue);
        }
        catch (Exception nfe) {
            throw new IllegalArgumentException("Invalid value for InttraCompanyId");
        }
    }

    private static void validateGlobalId(String identifierValue) {
        try {
            validateNumericValue(identifierValue);
        }
        catch (Exception nfe) {
            throw new IllegalArgumentException("Invalid value for GlobalId");
        }
    }

    private static void validateNumericValue(String valueStr) {
        Long value = Long.valueOf(valueStr);
        if(value <= 0) {
            throw new NumberFormatException("Invalid value");
        }
    }
}

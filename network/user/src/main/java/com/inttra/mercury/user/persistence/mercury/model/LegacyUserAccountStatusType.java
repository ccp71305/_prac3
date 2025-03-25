package com.inttra.mercury.user.persistence.mercury.model;

import lombok.Getter;

public enum LegacyUserAccountStatusType {
    ACTIVE("ACT", "ACTIVE"),
    SUSPENDED("SUS", "SUSPENDED"),
    LOCKED_OUT("LKD", "LOCKED_OUT"),
    DELETED("DEL", "DELETED");

    LegacyUserAccountStatusType(String status, String cloudStatus) {
        this.status = status;
        this.cloudStatus = cloudStatus;
    }

    @Getter
    private String status;
    @Getter
    private String cloudStatus;

    public static LegacyUserAccountStatusType fromStatus(String status) {
        for (LegacyUserAccountStatusType type : LegacyUserAccountStatusType.values()) {
            if (type.getStatus().equalsIgnoreCase(status)) {
                return type;
            }
        }
        return null;
    }
}
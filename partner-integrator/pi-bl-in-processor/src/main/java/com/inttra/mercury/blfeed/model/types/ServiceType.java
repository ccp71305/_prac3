package com.inttra.mercury.blfeed.model.types;

import lombok.Getter;

public enum ServiceType {
    FCLFCL(1, "FCL/FCL"),
    FCLLCL(2, "FCL/LCL");

    @Getter
    private int id;

    @Getter
    private String description;

    ServiceType(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public static ServiceType fromValue(int id) {
        for (ServiceType serviceType : ServiceType.values()) {
            if (serviceType.id == id) {
                return serviceType;
            }
        }
        throw new IllegalArgumentException();
    }
}
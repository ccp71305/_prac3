package com.inttra.mercury.blfeed.model.types;

import lombok.Getter;

public enum VolumeType {
    MTQ(5, "Cubic Meters"),
    FTQ(6, "Cubic Feet");

    @Getter
    private int id;

    @Getter
    private String description;

    VolumeType(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public static VolumeType fromValue(int id) {
        for (VolumeType volumeType : VolumeType.values()) {
            if (volumeType.id == id) {
                return volumeType;
            }
        }
        throw new IllegalArgumentException();
    }
}
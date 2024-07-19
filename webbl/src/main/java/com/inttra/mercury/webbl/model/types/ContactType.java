package com.inttra.mercury.webbl.model.types;

public enum ContactType {
    InformationContact(1),
    AlternateContact(4),
    NotificationContact(3),
    EmergencyDangerousGoodsContact(9999);

    private final int id;

    ContactType(int id) {
        this.id = id;
    }

    public static ContactType fromValue(int id) {
        for (ContactType contactType : ContactType.values()) {
            if (contactType.id == id) {
                return contactType;
            }
        }
        throw new IllegalArgumentException();
    }

    public int getId() {
        return this.id;
    }
}
package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.Common.Types.ContactType;

public enum ContactTypeMap {
    INFORMATION_CONTACT(ContactType.InformationContact, com.e2open.watermill.proto.logistics.ContactType.CONTACT_TYPE_INFORMATION_CONTACT),
    ALTERNATE_CONTACT(ContactType.AlternateContact, com.e2open.watermill.proto.logistics.ContactType.CONTACT_TYPE_ALTERNATE_CONTACT),
    NOTIFICATION_CONTACT(ContactType.NotificationContact, com.e2open.watermill.proto.logistics.ContactType.CONTACT_TYPE_NOTIFICATION_CONTACT),
    CONFIRMED_WITH(ContactType.ConfirmedWith, com.e2open.watermill.proto.logistics.ContactType.CONTACT_TYPE_CONFIRMED_WITH),
    EQUIPMENT_CONTACT(ContactType.EquipmentContact, com.e2open.watermill.proto.logistics.ContactType.CONTACT_TYPE_EQUIPMENT_CONTACT),
    //EMERGENCY_DANGEROUS_GOODS_CONTACT(ContactType.EmergencyDangerousGoodsContact, com.e2open.watermill.proto.logistics.ContactType.CONTACT_TYPE_EMERGENCY_DANGEROUS_GOODS_CONTACT),
    DEFAULT(null, com.e2open.watermill.proto.logistics.ContactType.CONTACT_TYPE_UNSPECIFIED);

    private final ContactType value;
    private final com.e2open.watermill.proto.logistics.ContactType protobufValue;

    ContactTypeMap(ContactType value, com.e2open.watermill.proto.logistics.ContactType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.ContactType resolve(ContactType contactType) {
        ContactTypeMap[] values = ContactTypeMap.values();
        for (ContactTypeMap val : values) {
            if (val.value == contactType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}
/*
    InformationContact,
            AlternateContact,
            NotificationContact,
            ConfirmedWith,
            EquipmentContact,
            EmergencyDangerousGoodsContact;

 */
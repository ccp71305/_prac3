package com.inttra.mercury.webbl.model.types;

import lombok.Getter;

public enum LocationType {
    PortOfDischarge(1),
    PlaceOfDelivery(2),
    PortOfLoading(3),
    GoodsOrigin(4),
    PlaceOfReceipt(5),
    BLReleaseOffice(6),
    PlaceOfPayment(7),
    CollectChargeLocation(8),
    OnCarriagePlaceOfDelivery(9),
    OnCarriagePlaceOfReceipt(10),
    PreCarriagePlaceOfDelivery(11),
    PreCarriagePlaceOfReceipt(12),
    PrepaidChargeLocation(13),
    ContainerStuffingLocation(14);

    @Getter
    private final int id;

    LocationType(int id) {
        this.id = id;
    }

    public static LocationType fromValue(int id) {
        for (LocationType locationType : LocationType.values()) {
            if (locationType.id == id) {
                return locationType;
            }
        }
        throw new IllegalArgumentException();
    }
}

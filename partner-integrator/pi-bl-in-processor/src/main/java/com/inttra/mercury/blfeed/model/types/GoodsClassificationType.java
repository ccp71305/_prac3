package com.inttra.mercury.blfeed.model.types;

import lombok.Getter;

public enum GoodsClassificationType {
    SchedB(1),
    WCO(2);

    @Getter
    private int id;

    GoodsClassificationType(int id) {
        this.id = id;
    }

    public static GoodsClassificationType fromValue(int id) {
        for (GoodsClassificationType goodsClassificationType : GoodsClassificationType.values()) {
            if (goodsClassificationType.id == id) {
                return goodsClassificationType;
            }
        }
        throw new IllegalArgumentException();
    }
}

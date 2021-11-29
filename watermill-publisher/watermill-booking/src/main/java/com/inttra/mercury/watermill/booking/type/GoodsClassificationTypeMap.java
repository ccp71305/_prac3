package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsClassificationType;

public enum GoodsClassificationTypeMap {
    WCO(GoodsClassificationType.WCO, com.e2open.watermill.proto.logistics.GoodsClassificationType.GOODS_CLASSIFICATION_TYPE_WCO),
    SCHEDB(GoodsClassificationType.SchedB, com.e2open.watermill.proto.logistics.GoodsClassificationType.GOODS_CLASSIFICATION_TYPE_SCHEDB),
    DEFAULT(null, com.e2open.watermill.proto.logistics.GoodsClassificationType.GOODS_CLASSIFICATION_TYPE_UNSPECIFIED);

    private final GoodsClassificationType value;
    private final com.e2open.watermill.proto.logistics.GoodsClassificationType protobufValue;

    GoodsClassificationTypeMap(GoodsClassificationType value, com.e2open.watermill.proto.logistics.GoodsClassificationType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.GoodsClassificationType resolve(GoodsClassificationType goodsClassificationType) {
        GoodsClassificationTypeMap[] values = GoodsClassificationTypeMap.values();
        for (GoodsClassificationTypeMap val : values) {
            if (val.value.equals(goodsClassificationType))
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}
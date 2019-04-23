package com.inttra.mercury.bkfeed.transform.mapping;

import com.inttra.mercury.booking.model.INTTRACommon.Types.BillOfLadingType;
import com.inttra.mercury.common.schema.visibility.core.v1.BillOfLadingTypeValues;

import java.util.HashMap;

public class BillOfLadingTypeMapper{

    private HashMap<BillOfLadingTypeValues, BillOfLadingType> hashMap;

    private static BillOfLadingTypeMapper instance;

    private BillOfLadingTypeMapper() {
        setHashMap();
    }

    public static BillOfLadingTypeMapper getInstance() {
        if(instance == null) {
            instance = new BillOfLadingTypeMapper();
        }
        return instance;
    }


    public void setHashMap() {
        hashMap = new HashMap<>();
        hashMap.put(BillOfLadingTypeValues.BILL_OF_LADING_COPY, BillOfLadingType.BillOfLadingCopy);
        hashMap.put(BillOfLadingTypeValues.BILL_OF_LADING_ORIGINAL, BillOfLadingType.BillOfLadingOriginal);
        hashMap.put(BillOfLadingTypeValues.SEA_WAY_BILL, BillOfLadingType.SeaWayBill);
        hashMap.put(BillOfLadingTypeValues.HOUSE_BILL, BillOfLadingType.HouseBill);
    }

    public BillOfLadingType getMappingType(BillOfLadingTypeValues valueType) {
        return hashMap.getOrDefault(valueType, null);
    }
}

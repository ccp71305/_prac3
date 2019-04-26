package com.inttra.mercury.bkfeed.transform.mapping;

import com.inttra.mercury.booking.model.INTTRACommon.Types.BillOfLadingStatusType;
import com.inttra.mercury.common.schema.visibility.core.v1.BillOfLadingStatusTypeValues;

import java.util.HashMap;

public class BillOfLadingStatusTypeMapper  {

   private HashMap<BillOfLadingStatusTypeValues, BillOfLadingStatusType> hashMap;

   private static BillOfLadingStatusTypeMapper instance;

   private BillOfLadingStatusTypeMapper() {
       setHashMap();
   }

   public static BillOfLadingStatusTypeMapper getInstance() {
       if(instance == null) {
           instance = new BillOfLadingStatusTypeMapper();
       }
       return instance;
   }

    private void setHashMap() {
        hashMap = new HashMap<>();
        hashMap.put(BillOfLadingStatusTypeValues.FREIGHTED, BillOfLadingStatusType.Freighted);
        hashMap.put(BillOfLadingStatusTypeValues.NOT_FREIGHTED, BillOfLadingStatusType.NotFreighted);
    }

    public BillOfLadingStatusType getMappingType(BillOfLadingStatusTypeValues valueType) {
       return hashMap.getOrDefault(valueType, null);
    }
}

package com.inttra.mercury.booking.dynamodb;

import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class ListOfChargeTypeConverterTest {

    @Test
    public void testConvert(){
        ListOfChargeTypeConverter converter = new ListOfChargeTypeConverter();
        List<ChargeType> chargeTypes = new ArrayList<>();
        chargeTypes.add(ChargeType.AllCharges);
        chargeTypes.add(ChargeType.DestinationHaulage);
        String json = converter.convert(chargeTypes);

        Assertions.assertTrue(StringUtils.isNotBlank(json));
        Assertions.assertEquals(json, "[\"AllCharges\",\"DestinationHaulage\"]");

    }

    @Test
    public void testUnconvert(){
        ListOfChargeTypeConverter converter = new ListOfChargeTypeConverter();
        List<ChargeType> chargeTypes = converter.unconvert("[\"AllCharges\",\"DestinationHaulage\"]");

        Assertions.assertTrue(chargeTypes != null && !chargeTypes.isEmpty());
        Assertions.assertTrue(chargeTypes.size()==2);
        Assertions.assertEquals(chargeTypes.get(0), ChargeType.AllCharges);
        Assertions.assertEquals(chargeTypes.get(1), ChargeType.DestinationHaulage);

    }
}

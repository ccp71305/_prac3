package com.inttra.mercury.booking.dynamodb;

import com.inttra.mercury.booking.util.QuantitySupport;

import javax.measure.Quantity;

public class QuantityTypeConverter {

    public String convert(Quantity<?> quantity) {
        return QuantitySupport.toString(quantity);
    }

    public Quantity<?> unconvert(String s) {
        return QuantitySupport.fromString(s);
    }

}

package com.inttra.mercury.booking.dynamodb;

import javax.measure.Quantity;
import javax.measure.quantity.Dimensionless;
import javax.measure.quantity.Mass;
import org.testng.Assert;
import org.testng.annotations.Test;
import tec.uom.se.quantity.Quantities;
import tec.uom.se.unit.Units;

public class QuantityTypeConverterTest {

    @Test
    public void testSerializeDeserializeDimension() throws Exception {

        Quantity<Mass> q0 = Quantities.getQuantity(152.2, Units.KILOGRAM);

        QuantityTypeConverter converter = new QuantityTypeConverter();

        String s0 = converter.convert(q0);

        Assert.assertNotNull(s0);
        Assert.assertEquals(s0, "152.2 kg");

        Quantity<?> q1 = converter.unconvert(s0);

        Assert.assertNotNull(q1);
        Assert.assertEquals(q1, q0);
    }

    @Test
    public void testSerializeDeserializeDimensionless() throws Exception {

        Quantity<Dimensionless> q0 = Quantities.getQuantity(.762, Units.PERCENT);

        QuantityTypeConverter converter = new QuantityTypeConverter();

        String s0 = converter.convert(q0);

        Assert.assertNotNull(s0);
        Assert.assertEquals(s0, "0.762 %");

        Quantity<?> q1 = converter.unconvert(s0);

        Assert.assertNotNull(q1);
        Assert.assertEquals(q1, q0);
    }
}

package com.inttra.mercury.booking.util;

import javax.measure.Quantity;
import javax.measure.format.UnitFormat;
import javax.measure.spi.ServiceProvider;
import javax.measure.spi.UnitFormatService;
import tec.uom.se.quantity.Quantities;

public class QuantitySupport {

    private static final UnitFormatService unitFormatService =
        ServiceProvider.current().getUnitFormatService();

    public static final String toString(Quantity<?> quantity) {
        UnitFormat unitFormat = unitFormatService.getUnitFormat();
        return String.format("%s %s", quantity.getValue(), unitFormat.format(quantity.getUnit()));
    }

    public static final Quantity<?> fromString(String s) {
        UnitFormat unitFormat = unitFormatService.getUnitFormat();
        String[] parts = s.split(" ", 2);
        return Quantities.getQuantity(Double.parseDouble(parts[0]), unitFormat.parse(parts[1]));
    }
}

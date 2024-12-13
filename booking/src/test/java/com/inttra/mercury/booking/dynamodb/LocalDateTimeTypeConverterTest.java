package com.inttra.mercury.booking.dynamodb;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LocalDateTimeTypeConverterTest {

    @Test
    public void testConvert(){

        String dateStr = "2023-08-17T10:11:16.908732";

        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.nnnnnn");
        LocalDateTime ldt = LocalDateTime.parse(dateStr, format);
        LocalDateTimeTypeConverter converter = new LocalDateTimeTypeConverter();
        String dt = converter.convert(ldt);

        Assertions.assertTrue(dt != null);
        Assertions.assertEquals("2023-08-17T10:11:16.000908732", dt);


    }


    @Test
    public void testUnconvert(){

        String dateStr = "2023-08-17T10:11:16.908732";

        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.nnnnnn");
        LocalDateTime ldt = LocalDateTime.parse(dateStr, format);
        LocalDateTimeTypeConverter converter = new LocalDateTimeTypeConverter();
        LocalDateTime ldtActual = converter.unconvert("2023-08-17T10:11:16.000908732");

        Assertions.assertTrue(ldtActual != null);
        Assertions.assertEquals(ldt, ldtActual);


    }
}

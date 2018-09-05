package com.inttra.mercury.booking.dynamodb;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import org.testng.Assert;
import org.testng.annotations.Test;

public class OffsetDateTimeTypeConverterTest {


    @Test
    public void testSerializeDeserialize() {

        String original = "2017-10-27T02:43:33-05:00";

        OffsetDateTime odt0 = OffsetDateTime.parse(original);

        OffsetDateTimeTypeConverter converter = new OffsetDateTimeTypeConverter();

        String s0 = converter.convert(odt0);

        Assert.assertNotNull(s0);
        Assert.assertEquals(s0, original);

        OffsetDateTime odt1 = converter.unconvert(s0);

        Assert.assertNotNull(odt1);
        Assert.assertEquals(odt1, odt0);
    }

    @Test
    public void testSerializeLocal() {

        LocalDate date = LocalDate.now();

        OffsetDateTime odt0 = OffsetDateTime.of(LocalDateTime.of(date, LocalTime.MIDNIGHT), ZoneOffset.UTC);

        OffsetDateTimeTypeConverter converter = new OffsetDateTimeTypeConverter();

        OffsetDateTime odt1 = converter.unconvert(date.format(DateTimeFormatter.ISO_DATE));

        Assert.assertNotNull(odt1);
        Assert.assertEquals(odt1, odt0);
    }
}

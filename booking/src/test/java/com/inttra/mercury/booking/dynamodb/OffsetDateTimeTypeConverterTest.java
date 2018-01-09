package com.inttra.mercury.booking.dynamodb;

import java.time.OffsetDateTime;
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
}

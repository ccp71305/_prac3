package com.inttra.mercury.oceanschedules.process.outbound.service.adapters;

import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

@RunWith(JMockit.class)
public class TokenResolverTest {

    @Test
    public void validResolve() {
        ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of("UTC"));
        String pattern = "[mftId]-[scac]_[YYYYMMDD]"  ;
        TokenResolver tokenResolver = new TokenResolver();
        String expectedValue = "THIS IS MFT ID-THIS IS A SCAC_" + zonedDateTime.format(DateTimeFormatter.ISO_LOCAL_DATE).replace("-","");
        String result = tokenResolver.resolve(pattern, "THIS IS A SCAC", null, "THIS IS MFT ID", null, null);
        assertEquals(expectedValue, result);

    }

    @Test
    public void inValidResolve() {
        ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of("UTC"));
        String pattern = "[mftId]-[scac]_[YYYYMMDD]"  ;
        TokenResolver tokenResolver = new TokenResolver();
        String expectedValue = "THIS IS MFT ID-THIS IS A SCAC_" + zonedDateTime.format(DateTimeFormatter.ISO_LOCAL_DATE).replace("-","");
        String result = tokenResolver.resolve(pattern, null, null, "THIS IS MFT ID", null, null);
        assertNotEquals(expectedValue, result);

    }
}
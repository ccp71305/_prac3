package com.inttra.mercury.oceanschedules.process.outbound.service.adapters;

import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.ZoneId;
import java.time.ZonedDateTime;

@RunWith(JMockit.class)
public class TokenResolverTest {

    private final String allTokenPattern = TokenResolver.DATE +
            TokenResolver.FORMAT +
            TokenResolver.GMT_DATE +
            TokenResolver.IP_NAME +
            TokenResolver.MFT_ID +
            TokenResolver.RANDOM_SEQ +
            TokenResolver.RANDOM_SEQ_1 +
            TokenResolver.SCAC +
            TokenResolver.TP_CODE;
    private final String value = "1234";
    private final ZonedDateTime date = ZonedDateTime.of(2019,1,1,1,1,1,1, ZoneId.of("UTC"));
    private final String gmtDateValue = "20190101010101";
    private final String dateValue = "20190101";
    private TokenResolver tokenResolver;

    @Before
    public void setUp() throws Exception {
        tokenResolver = new TokenResolver();
    }

    @Test
    public void hasScacToken() {
        Assert.assertTrue(tokenResolver.hasScacToken(allTokenPattern));
    }

    @Test
    public void resolveScacToken() {
        Assert.assertTrue(tokenResolver.resolveScacToken(allTokenPattern,value).contains(value));
    }

    @Test
    public void hasRandomSeqToken() {
        Assert.assertTrue(tokenResolver.hasRandomSeqToken(allTokenPattern));
    }

    @Test
    public void resolveRandomSeqToken() {
        Assert.assertFalse(tokenResolver.resolveRandomSeqToken(allTokenPattern).contains(TokenResolver.RANDOM_SEQ));
    }

    @Test
    public void hasRandomSeq1Token() {
        Assert.assertTrue(tokenResolver.hasRandomSeq1Token(allTokenPattern));
    }

    @Test
    public void resolveRandomSeq1Token() {
        Assert.assertFalse(tokenResolver.resolveRandomSeq1Token(allTokenPattern).contains(TokenResolver.RANDOM_SEQ_1));
    }

    @Test
    public void hasGmtDateToken() {
        Assert.assertTrue(tokenResolver.hasGmtDateToken(allTokenPattern));
    }

    @Test
    public void resolveGmtDateToken() {
        Assert.assertTrue(tokenResolver.resolveGmtDateToken(allTokenPattern,date).contains(gmtDateValue));
    }

    @Test
    public void hasDateToken() {
        Assert.assertTrue(tokenResolver.hasDateToken(allTokenPattern));
    }

    @Test
    public void resolveDateToken() {
        Assert.assertTrue(tokenResolver.resolveGmtDateToken(allTokenPattern,date).contains(dateValue));
    }

    @Test
    public void hasFormatToken() {
        Assert.assertTrue(tokenResolver.hasFormatToken(allTokenPattern));
    }

    @Test
    public void resolveFormatToken() {
        Assert.assertTrue(tokenResolver.resolveFormatToken(allTokenPattern,value).contains(value));
    }

    @Test
    public void hasMftIdToken() {
        Assert.assertTrue(tokenResolver.hasMftIdToken(allTokenPattern));
    }

    @Test
    public void resolveMftIdToken() {
        Assert.assertTrue(tokenResolver.resolveMftIdToken(allTokenPattern,value).contains(value));
    }

    @Test
    public void hasIpNameToken() {
        Assert.assertTrue(tokenResolver.hasIpNameToken(allTokenPattern));
    }

    @Test
    public void resolveIpNameToken() {
        Assert.assertTrue(tokenResolver.resolveIpNameToken(allTokenPattern,value).contains(value));
    }

    @Test
    public void hasTpCodeToken() {
        Assert.assertTrue(tokenResolver.hasTpCodeToken(allTokenPattern));
    }

    @Test
    public void resolveTpCodeToken() {
        Assert.assertTrue(tokenResolver.resolveTpCodeToken(allTokenPattern,value).contains(value));
    }

}
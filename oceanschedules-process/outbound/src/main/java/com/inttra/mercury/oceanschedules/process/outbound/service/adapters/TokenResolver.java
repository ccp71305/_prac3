package com.inttra.mercury.oceanschedules.process.outbound.service.adapters;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

@Slf4j
/**
 * This class is sued to resolve pattens within a string
 * Provides access to check and resolve known patterns, individually
 */
public class TokenResolver {
    // Token values
    public static final String SCAC = "[scac]";
    public static final String RANDOM_SEQ = "[randomSequence]";
    public static final String RANDOM_SEQ_1 = "[randomSequence1]";
    public static final String GMT_DATE = "[gmtDateTime]";
    public static final String DATE = "[YYYYMMDD]";
    public static final String FORMAT = "[format]";
    public static final String MFT_ID = "[mftId]";
    public static final String IP_NAME = "[ipName]";
    public static final String TP_CODE = "[tpCode]";

    private static final String GMT_DATE_FORMAT = "yyyyMMddHHmmss";
    private static final String DATE_FORMAT = "yyyyMMdd";

    public boolean hasScacToken(String pattern) {
        return pattern.contains(SCAC);
    }

    public String resolveScacToken(String pattern, String value) {
        return replace(pattern, SCAC, value);
    }

    public boolean hasRandomSeqToken(String pattern) {
        return pattern.contains(RANDOM_SEQ);
    }

    public String resolveRandomSeqToken(String pattern) {
        return replace(pattern, RANDOM_SEQ, RandomStringUtils.randomNumeric(10));
    }

    public boolean hasRandomSeq1Token(String pattern) {
        return pattern.contains(RANDOM_SEQ_1);
    }

    public String resolveRandomSeq1Token(String pattern) {
        return replace(pattern, RANDOM_SEQ_1, RandomStringUtils.randomNumeric(10));
    }

    public boolean hasGmtDateToken(String pattern) {
        return pattern.contains(GMT_DATE);
    }

    public String resolveGmtDateToken(String pattern, ZonedDateTime value) {
        return replace(pattern, GMT_DATE, DateTimeFormatter.ofPattern(GMT_DATE_FORMAT).format(value));
    }

    public boolean hasDateToken(String pattern) {
        return pattern.contains(DATE);
    }

    public String resolveDateToken(String pattern, ZonedDateTime value) {
        return replace(pattern, DATE, DateTimeFormatter.ofPattern(DATE_FORMAT).format(value));
    }

    public boolean hasFormatToken(String pattern) {
        return pattern.contains(FORMAT);
    }

    public String resolveFormatToken(String pattern, String value) {
        return replace(pattern, FORMAT, value);
    }

    public boolean hasMftIdToken(String pattern) {
        return pattern.contains(MFT_ID);
    }

    public String resolveMftIdToken(String pattern, String value) {
        return replace(pattern, MFT_ID, value);
    }

    public boolean hasIpNameToken(String pattern) {
        return pattern.contains(IP_NAME);
    }

    public String resolveIpNameToken(String pattern, String value) {
        return replace(pattern, IP_NAME, value);
    }

    public boolean hasTpCodeToken(String pattern) {
        return pattern.contains(TP_CODE);
    }

    public String resolveTpCodeToken(String pattern, String value) {
        return replace(pattern, TP_CODE, value);
    }

    private String replace(String pattern, String token, String value) {
        if (pattern.contains(token)) {
            pattern =  pattern.replace(token, Objects.toString(value, ""));
        }
        return pattern;
    }

}

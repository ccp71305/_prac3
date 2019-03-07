package com.inttra.mercury.oceanschedules.process.outbound.service.adapters;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

@Slf4j
public class TokenResolver {
    private static final String GMT_DATE_FORMAT = "yyyyMMddHHmmss";
    private static final String DATE_FORMAT = "yyyyMMdd";
    private static final String SCAC = "[scac]";
    private static final String RANDOM_SEQ = "[randomSequence]";
    private static final String RANDOM_SEQ_1 = "[randomSequence1]";
    private static final String GMT_DATE = "[gmtDateTime]";
    private static final String DATE = "[YYYYMMDD]";
    private static final String FORMAT = "[format]";
    private static final String MFT_ID = "[mftId]";
    private static final String IP_NAME = "[ipName]";
    private static final String TP_CODE = "[tpCode]";

    /**
     * Resolve tokens in pattern
     * "[token1]-[token2]"  resolves to "value1-value2"
     * @param pattern - Pattern containing tokens
     * @param scacOrAlias - Carrier SCAC code or customer's alias for a carrier
     * @param format - Format ID of OS Outbound format
     * @param mftId - MFT ID (FTP Folder name) of integration profile
     * @param inttraTpId - Legacy (Oracle) Trading Partner ID
     * @param ipName - Integration Profile Name
     * @return String with resolved tokens
     */
    public String resolve(String pattern,
                          String scacOrAlias,
                          String format,
                          String mftId,
                          String inttraTpId,
                          String ipName) {
        ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of("UTC"));
        pattern = replace(pattern, RANDOM_SEQ, RandomStringUtils.randomNumeric(10));
        pattern = replace(pattern, RANDOM_SEQ_1, RandomStringUtils.randomNumeric(10));
        pattern = replace(pattern, GMT_DATE, DateTimeFormatter.ofPattern(GMT_DATE_FORMAT).format(zonedDateTime));
        pattern = replace(pattern, DATE, DateTimeFormatter.ofPattern(DATE_FORMAT).format(zonedDateTime));
        pattern = replace(pattern, SCAC, scacOrAlias);
        pattern = replace(pattern, FORMAT, format);
        pattern = replace(pattern, MFT_ID, mftId);
        pattern = replace(pattern, TP_CODE, inttraTpId);
        pattern = replace(pattern, IP_NAME, ipName);

        return pattern;
    }

    private String replace(String pattern, String token, String value) {
        if (pattern.contains(token)) {
            pattern =  pattern.replace(token, Objects.toString(value, ""));
        }
        return pattern;
    }

}

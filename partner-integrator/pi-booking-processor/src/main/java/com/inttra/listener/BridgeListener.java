package com.inttra.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mq.MQService;
import com.inttra.pi.booking.BookingPIApplicationConfig;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

@Slf4j
public class BridgeListener extends AbstractListener {
    private final static String XLOG_ID = "xlogid";
    private final static String ORIGINAL_FILENAME = "originalfilename";
    private final static String IN_FTP_FILE_PICKUP_TIME = "inftpfilepickuptime";
    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss.SS";
    static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN);
    private final ObjectMapper objectMapper = new ObjectMapper();
    //private Map<Pattern, String> filterPatterns;
    private Clock clock;

    public BridgeListener(BookingPIApplicationConfig configuration, MQService mqService,
                          Clock clock) {
        super(configuration, mqService);
        this.clock = clock;
    }

    @Override
    public void process(String content, String s3TargetFolder) throws Exception {
        log.info("Content -> " + content);
    }

}

package com.inttra.mercury.oceanschedules.process.parser;

import com.google.common.collect.Lists;
import com.inttra.mercury.oceanschedules.process.reporter.ReportLine;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

/**
 *
 *
 */
@Slf4j
public class InboundLogFileParser {

    public Function<List<String>, List<ReportLine>> extractErrors() {
        return (List<String> content) -> {
            if (content != null) {
                return content.stream().map((String s3ObjectKey) -> {
                    log.info("extracting errors file");
                    ReportLine reportLine1 = new ReportLine("myCarrier1", LocalDateTime.now(), LocalDateTime.now(), 1, "", "", 1, "");
                    ReportLine reportLine2 = new ReportLine("myCarrier2", LocalDateTime.now(), LocalDateTime.now(), 1, "", "", 1, "");
                    ReportLine reportLine3 = new ReportLine("myCarrier3", LocalDateTime.now(), LocalDateTime.now(), 1, "", "", 1, "");
                    return Lists.newArrayList(reportLine1, reportLine2, reportLine3);
                }).flatMap((List<ReportLine> lines) -> lines.stream()).collect(Collectors.toList());
            }
            return Collections.emptyList();
        };
    }
}

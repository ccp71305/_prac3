package com.inttra.mercury.oceanschedules.process.reporter.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.parser.InboundLogFileParser;
import com.inttra.mercury.oceanschedules.process.parser.ReportLine;
import com.inttra.mercury.oceanschedules.process.storage.S3StorageManager;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ReporterService implements Serializable {

    private final InboundLogFileParser inboundLogFileParser;
    private final S3StorageManager s3StorageManager;

    @Inject
    public ReporterService(InboundLogFileParser inboundLogFileParser, S3StorageManager s3StorageManager) {
        this.inboundLogFileParser = inboundLogFileParser;
        this.s3StorageManager = s3StorageManager;
    }

    public void generateInboundReport() {
        log.info("Inbound report requested.");
        List<String> s3ObjectKeys = s3StorageManager.getS3ObjectListingKeysByToday();
        log.info("s3ObjectListing for today - " + s3ObjectKeys);
        List<ReportLine> reportLines = s3ObjectKeys.parallelStream()
                .map((String key) -> {
                    return s3StorageManager.getContent(key);
                }).filter((List<String> content) -> content != null && !content.isEmpty())
                .map(inboundLogFileParser.parseInboundLogs())
                .filter(Objects::nonNull)
                .flatMap((List<ReportLine> lines) -> lines.stream())
                .collect(Collectors.toList());
        s3StorageManager.writeReportFileToS3(reportLines);
    }

}

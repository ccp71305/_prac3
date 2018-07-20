package com.inttra.mercury.oceanschedules.process.parser;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.storage.S3StorageManager;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import lombok.extern.slf4j.Slf4j;

/**
 *
 *
 */
@Slf4j
public class InboundLogFileParser {

    private static final String ERROR_TAG = "error";
    private static final String WARNING_TAG = "warning";
    private static final String SCAC_CRN_PATTERN = "[A-Z]+_[A-Z]+";
    private final S3StorageManager s3StorageManager;

    @Inject
    public InboundLogFileParser(S3StorageManager s3StorageManager) {
        this.s3StorageManager = s3StorageManager;
    }

    public Function<List<String>, List<ReportLine>> parseInboundLogs() {
        return (List<String> s3ObjectKeys) -> {
            List<ReportLine> reportLines = new ArrayList<>();
            if (s3ObjectKeys != null) {
                s3ObjectKeys.forEach((s3ObjectKey) -> {
                    List<String> logLines = s3StorageManager.getContent(s3ObjectKey);
                    LogFileContext logFileContext = parseLogFileContext(logLines);
                    logLines.stream().filter(isErrorOrWarn())
                            .forEach((logLine) -> {
                                reportLines.add(buildReportLine(logLine, logFileContext));
                            });
                });
            }
            return reportLines;
        };
    }

    private LogFileContext parseLogFileContext(List<String> logLines) {
        return new LogFileContext();
    }

    private Predicate<String> isErrorOrWarn() {
        return (String logLine) -> {
            if (logLine == null) {
                return false;
            }
            return logLine.contains(ERROR_TAG) || logLine.contains(WARNING_TAG);
        };
    }

    private ReportLine buildReportLine(String logLine, LogFileContext logFileContext) {
        String[] logLineParts = logLine.split(" ");
        String scac = "";
        String crn = "";
        for (String logLinePart : logLineParts) {
            if (logLinePart.matches(SCAC_CRN_PATTERN)) {
                String[] scacCrnParts = logLinePart.split(logLinePart);
                scac = scacCrnParts[0];
                crn = scacCrnParts[1];
            }
        }
        return new ReportLine(scac, logFileContext.getProcessedDate(), logFileContext.getEdiDate(), 1, crn, "", 1, logLine);
    }

}

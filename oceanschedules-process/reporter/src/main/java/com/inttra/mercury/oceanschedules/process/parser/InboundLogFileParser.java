package com.inttra.mercury.oceanschedules.process.parser;

import com.google.inject.Inject;
import static com.inttra.mercury.oceanschedules.process.parser.ContextEvaluator.NUM_CONTEXT_LINES;
import com.inttra.mercury.oceanschedules.process.storage.S3StorageManager;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;
import lombok.extern.slf4j.Slf4j;

/**
 *
 *
 */
@Slf4j
public class InboundLogFileParser {

    private final S3StorageManager s3StorageManager;
    private final ContextEvaluator contextEvaluator;

    @Inject
    public InboundLogFileParser(S3StorageManager s3StorageManager, ContextEvaluator contextEvaluator) {
        this.s3StorageManager = s3StorageManager;
        this.contextEvaluator = contextEvaluator;
    }

    public Function<List<String>, List<ReportLine>> parseInboundLogs() {
        return (List<String> logLines) -> {
            List<ReportLine> reportLines = new ArrayList<>();
            if (logLines != null) {
                LogFileContext logFileContext = parseLogFileContext(logLines);
                IntStream.range(NUM_CONTEXT_LINES, logLines.size()).filter((int index) -> contextEvaluator.isErrorOrWarn().test(logLines.get(index)))
                        .forEach((int index) -> {
                            reportLines.add(buildReportLine(logLines.get(index), logFileContext));
                        });
            }
            return reportLines;
        };
    }

    private LogFileContext parseLogFileContext(List<String> logLines) {
        LogFileContext logFileContext = new LogFileContext();
        if (logLines.size() > NUM_CONTEXT_LINES) {
            for (int c = 0; c <= NUM_CONTEXT_LINES; c++) {
                contextEvaluator.checkAndSetContextParameters(logLines.get(c), logFileContext);
            }
        }
        return logFileContext;
    }

    private ReportLine buildReportLine(String logLine, LogFileContext logFileContext) {
        String lineContextScac = logFileContext.getScac();
        String lineContextCrn = logFileContext.getConveyanceReferenceNumber();
        contextEvaluator.checkAndSetLineContext(logLine, lineContextScac, lineContextCrn);
        return new ReportLine(lineContextScac,
                logFileContext.getProcessedDate(),
                logFileContext.getEdiDate(),
                logFileContext.getInterchangeControlReferenceNumber(),
                lineContextCrn,
                logFileContext.getEdiId(),
                1,
                logLine);
    }

}

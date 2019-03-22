package com.inttra.mercury.rates.batch.infrastructure.logging;

import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import lombok.AllArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@AllArgsConstructor
public class PrettifiedSpy implements Spy {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss SSS");
    private static final String INFO = "INFO";
    private static final String DEBUG = "DEBUG";
    private static final String ERROR = "ERROR";
    private static final String WARN = "WARNING";

    private final Spy recruiter;
    private final Clock clock;

    @Override
    public void obtainInfoData(String message) {
        recruiter.obtainInfoData(addWithDate(INFO, message));
    }

    @Override
    public void obtainDebugData(String message) {
        recruiter.obtainDebugData(addWithDate(DEBUG, message));
    }

    @Override
    public void obtainWarnData(String message) {
        recruiter.obtainWarnData(addWithDate(WARN, message));
    }

    @Override
    public void obtainErrorData(String message) {
        recruiter.obtainErrorData(addWithDate(ERROR, message));
    }

    @Override
    public void obtainErrorData(String message, Exception ex) {
        recruiter.obtainErrorData(addWithDate(ERROR, message), ex);
    }

    @Override
    public List<String> getData() {
        return recruiter.getData();
    }

    @Override
    public String formatReportItem(String originalFileName, CanonicalRate canonicalRate) {
        return recruiter.formatReportItem(originalFileName, canonicalRate);
    }

    private String addWithDate(String level, String message) {
        return level + " [" + LocalDateTime.now(clock).format(DATE_TIME_FORMATTER) + "] - " + message;
    }
}

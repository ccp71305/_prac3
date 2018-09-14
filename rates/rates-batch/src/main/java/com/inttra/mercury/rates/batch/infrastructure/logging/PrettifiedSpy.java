package com.inttra.mercury.rates.batch.infrastructure.logging;

import com.inttra.mercury.rates.batch.infrastructure.Spy;
import lombok.AllArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@AllArgsConstructor
public class PrettifiedSpy implements Spy {
    private static final String INFO = "INFO";
    private static final String DEBUG = "DEBUG";
    private static final String ERROR = "ERROR";

    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss SSS";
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

    private String addWithDate(String level, String message) {
        StringBuilder str = new StringBuilder();
        str.append(level).append(" [").append(LocalDateTime.now(clock).format(DateTimeFormatter.ofPattern(DATE_FORMAT)))
                .append("] - ").append(message);

        return str.toString();
    }
}

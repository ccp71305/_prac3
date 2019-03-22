package com.inttra.mercury.rates.batch.infrastructure.logging;

import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@AllArgsConstructor
public class LoggingSpy implements Spy {
    private final Spy recruiter;

    @Override
    public void obtainInfoData(String message) {
        log.info(message);
        if (log.isInfoEnabled()) {
            recruiter.obtainInfoData(message);
        }
    }

    @Override
    public void obtainDebugData(String message) {
        log.debug(message);
        if (log.isDebugEnabled()) {
            recruiter.obtainDebugData(message);
        }
    }

    @Override
    public void obtainWarnData(String message) {
        log.warn(message);
        if (log.isWarnEnabled()) {
            recruiter.obtainWarnData(message);
        }
    }

    @Override
    public void obtainErrorData(String message) {
        log.error(message);
        if (log.isErrorEnabled()) {
            recruiter.obtainErrorData(message);
        }
    }

    @Override
    public void obtainErrorData(String message, Exception ex) {
        log.error(message, ex);
        if (log.isErrorEnabled()) {
            recruiter.obtainErrorData(message, ex);
        }
    }

    @Override
    public String formatReportItem(String originalFileName, CanonicalRate canonicalRate) {
        return recruiter.formatReportItem(originalFileName, canonicalRate);
    }

    @Override
    public List<String> getData() {
        return recruiter.getData();
    }
}

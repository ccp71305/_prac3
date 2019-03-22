package com.inttra.mercury.rates.batch.infrastructure;

import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;

import java.util.List;

public interface Spy {
    void obtainInfoData(String message);

    void obtainDebugData(String message);

    void obtainWarnData(String message);

    void obtainErrorData(String message);

    void obtainErrorData(String message, Exception ex);

    List<String> getData();

    String formatReportItem(String originalFileName, CanonicalRate canonicalRate);
}

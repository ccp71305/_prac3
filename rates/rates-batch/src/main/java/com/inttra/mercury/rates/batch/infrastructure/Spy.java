package com.inttra.mercury.rates.batch.infrastructure;

import java.util.List;

public interface Spy {
    void obtainInfoData(String message);

    void obtainDebugData(String message);

    void obtainWarnData(String message);

    void obtainErrorData(String message);

    void obtainErrorData(String message, Exception ex);

    List<String> getData();
}

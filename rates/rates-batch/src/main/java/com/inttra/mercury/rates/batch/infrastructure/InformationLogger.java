package com.inttra.mercury.rates.batch.infrastructure;

public interface InformationLogger {

    void addInfoLog(String message);

    void addDebugLog(String message);

    void addErrorLog(String message);

    void addErrorLog(String message, Exception ex);

    default void save() {}
}

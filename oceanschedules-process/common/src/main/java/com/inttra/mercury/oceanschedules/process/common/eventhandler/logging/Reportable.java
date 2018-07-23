package com.inttra.mercury.oceanschedules.process.common.eventhandler.logging;

import java.util.function.Predicate;

/**
 *
 *
 */
public interface Reportable {

    static final String ERROR_TAG = "error";
    static final String WARNING_TAG = "warning";

    public default Predicate<String> isErrorOrWarn() {

        return (String logLine) -> {
            if (logLine == null) {
                return false;
            }
            return logLine.contains(ERROR_TAG) || logLine.contains(WARNING_TAG);
        };
    }
}

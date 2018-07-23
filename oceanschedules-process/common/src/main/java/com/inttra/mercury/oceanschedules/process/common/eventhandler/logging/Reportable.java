package com.inttra.mercury.oceanschedules.process.common.eventhandler.logging;

import static com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger.ERROR_TAG;
import static com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger.WARN_TAG;
import java.util.function.Predicate;

/**
 *
 *
 */
public interface Reportable {

    public default Predicate<String> isErrorOrWarn() {

        return (String logLine) -> {
            if (logLine == null) {
                return false;
            }
            return logLine.contains(ERROR_TAG) || logLine.contains(WARN_TAG);
        };
    }
}

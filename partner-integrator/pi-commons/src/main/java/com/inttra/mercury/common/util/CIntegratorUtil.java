package com.inttra.mercury.common.util;

import lombok.extern.slf4j.Slf4j;

import java.io.PrintWriter;
import java.io.StringWriter;

// TODO: Auto-generated Javadoc

/**
 * The Class CIntegratorUtil.
 */
@Slf4j
public class CIntegratorUtil {

    private static final String EMPTY_STRING = "";

    /**
     * Printable form of the stack trace
     *
     * @param e Throwable instance
     * @return StackTrace of the throwable as String
     */
    public static String getStackTrace(Throwable e) {

        String stackTrace = EMPTY_STRING;
        try {
            if (e != null) {
                StringWriter writer = new StringWriter();
                e.printStackTrace(new PrintWriter(writer));
                stackTrace = writer.toString();
            }
        } catch (Throwable t) {
            log.error("Exception in getting stacktrace" + t.getMessage());
        }
        return stackTrace;
    }

}

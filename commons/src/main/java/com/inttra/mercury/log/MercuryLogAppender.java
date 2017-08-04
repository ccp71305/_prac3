package com.inttra.mercury.log;

/**
 * Interface used for defining log appenders used for mercury services logging.
 * Allows overriding a default method to
 *
 */
public interface MercuryLogAppender {

    public void appendToBuffer(String elementName, String elementLine);

    public void appendToLog();

    default public String getFormattedMessage(String logMessage) {
        return "[" + logMessage + "]\n";
    }
}

package com.inttra.mercury.oceanschedules.process.parser;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.Reportable;

/**
 *
 *
 */
public class ContextEvaluator implements Reportable {

    public static final int NUM_CONTEXT_LINES = 15;
    private final String COLON = ":";
    private final String SCAC = "scac";
    private final String EDI_ID = "ediId";
    private final String INTERCHANGE_REFERENCE_NUMBER = "interchangeControlReferenceNumber";
    private final String ROOT_WORKFLOW_ID = "rootWorkflowId";
    private final String FILE_NAME = "fileName";
    private final String SCAC_CRN_PATTERN = "[A-Z]+_[A-Z]+";

    public void checkAndSetContextParameters(String logLine, LogFileContext logFileContext) {
        if (logLine != null && logFileContext != null) {
            if (logLine.contains(SCAC)) {
                logFileContext.setScac(getColonDelimitedValue(logLine));
            } else if (logLine.contains(EDI_ID)) {
                logFileContext.setEdiId(getColonDelimitedValue(logLine));
            } else if (logLine.contains(INTERCHANGE_REFERENCE_NUMBER)) {
                logFileContext.setInterchangeControlReferenceNumber(getColonDelimitedValue(logLine));
            } else if (logLine.contains(ROOT_WORKFLOW_ID)) {
                logFileContext.setRootWorkflowId(getColonDelimitedValue(logLine));
            } else if (logLine.contains(FILE_NAME)) {
                logFileContext.setFileName(getColonDelimitedValue(logLine));
            }
        }
    }

    public void checkAndSetLineContext(String logLine, String lineContextScac, String lineContextCrn) {
        if (logLine != null) {
            String[] logLineParts = logLine.split(" ");
            for (String logLinePart : logLineParts) {
                if (logLinePart.matches(SCAC_CRN_PATTERN)) {
                    String[] scacCrnParts = logLinePart.split(logLinePart);
                    if (scacCrnParts.length > 1) {
                        if (lineContextScac == null) {
                            lineContextScac = scacCrnParts[0];
                        }
                        if (lineContextCrn == null) {
                            lineContextCrn = scacCrnParts[1];
                        }
                    }
                }
            }
        }
    }

    private String getColonDelimitedValue(String logLine) {
        String value = null;
        if (logLine != null) {
            String[] logLineParts = logLine.split(COLON);
            if (logLineParts.length > 1) {
                value = logLineParts[1];
            }
        }
        return value;
    }
}

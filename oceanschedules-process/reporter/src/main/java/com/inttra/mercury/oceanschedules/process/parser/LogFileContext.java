package com.inttra.mercury.oceanschedules.process.parser;

import java.time.LocalDateTime;

/**
 *
 *
 */
public class LogFileContext {

    private String scac;
    private String interchangeControlReferenceNumber;
    private LocalDateTime processedDate = LocalDateTime.now();
    private LocalDateTime ediDate = LocalDateTime.now();

    public String getScac() {
        return scac;
    }

    public void setScac(String scac) {
        this.scac = scac;
    }

    public String getInterchangeControlReferenceNumber() {
        return interchangeControlReferenceNumber;
    }

    public void setInterchangeControlReferenceNumber(String interchangeControlReferenceNumber) {
        this.interchangeControlReferenceNumber = interchangeControlReferenceNumber;
    }

    public LocalDateTime getProcessedDate() {
        return processedDate;
    }

    public void setProcessedDate(LocalDateTime processedDate) {
        this.processedDate = processedDate;
    }

    public LocalDateTime getEdiDate() {
        return ediDate;
    }

    public void setEdiDate(LocalDateTime ediDate) {
        this.ediDate = ediDate;
    }

}

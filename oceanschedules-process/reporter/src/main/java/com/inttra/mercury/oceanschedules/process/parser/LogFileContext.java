package com.inttra.mercury.oceanschedules.process.parser;

import java.time.LocalDateTime;

/**
 *
 *
 */
public class LogFileContext {

    private String scac;
    private String interchangeControlReferenceNumber;
    private String conveyanceReferenceNumber;
    private String ediId;
    private LocalDateTime processedDate = LocalDateTime.now();
    private LocalDateTime ediDate = LocalDateTime.now();
    private String rootWorkflowId;
    private String fileName;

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

    public String getConveyanceReferenceNumber() {
        return conveyanceReferenceNumber;
    }

    public void setConveyanceReferenceNumber(String conveyanceReferenceNumber) {
        this.conveyanceReferenceNumber = conveyanceReferenceNumber;
    }

    public String getEdiId() {
        return ediId;
    }

    public void setEdiId(String ediId) {
        this.ediId = ediId;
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

    public String getRootWorkflowId() {
        return rootWorkflowId;
    }

    public void setRootWorkflowId(String rootWorkflowId) {
        this.rootWorkflowId = rootWorkflowId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

}

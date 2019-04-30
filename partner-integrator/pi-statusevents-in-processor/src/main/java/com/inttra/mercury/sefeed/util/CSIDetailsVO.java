/*
 * Cognizant PROPRIETARY/CONFIDENTIAL.
 * Copyright � 2010, Cognizant Technology Solutions. All rights reserved.  
 * Unauthorized use, review, disclosure is strictly prohibited and may be unlawful.
 */
package com.inttra.mercury.sefeed.util;


/**
 * VO to set the values retrieved from DB
 *
 * @author kmc002
 * @version last updated : Jul 11, 2013
 * @see
 */
public class CSIDetailsVO {
    String transactionSeq;
    String originalSIId;
    String siType;
    String messageDate;
    String creationDate;
    String messageDateFormat;
    String creationDateFormat;


    /**
     * @return the transactionSeq
     */
    public String getTransactionSeq() {

        return transactionSeq;
    }


    /**
     * @param transactionSeq the transactionSeq to set
     */
    public void setTransactionSeq(String transactionSeq) {

        this.transactionSeq = transactionSeq;
    }


    /**
     * @return the originalSIId
     */
    public String getOriginalSIId() {

        return originalSIId;
    }


    /**
     * @param originalSIId the originalSIId to set
     */
    public void setOriginalSIId(String originalSIId) {

        this.originalSIId = originalSIId;
    }


    /**
     * @return the siType
     */
    public String getSiType() {

        return siType;
    }


    /**
     * @param siType the siType to set
     */
    public void setSiType(String siType) {

        this.siType = siType;
    }


    /**
     * @return the messageDate
     */
    public String getMessageDate() {

        return messageDate;
    }


    /**
     * @param messageDate the messageDate to set
     */
    public void setMessageDate(String messageDate) {

        this.messageDate = messageDate;
    }


    public String getCreationDate() {
        return creationDate;
    }


    public void setCreationDate(String creationDate) {
        this.creationDate = creationDate;
    }


    /**
     * @return the messageDateFormat
     */
    public String getMessageDateFormat() {

        return messageDateFormat;
    }


    /**
     * @param messageDateFormat the messageDateFormat to set
     */
    public void setMessageDateFormat(String messageDateFormat) {

        this.messageDateFormat = messageDateFormat;
    }


    /**
     * @return the creationDateFormat
     */
    public String getCreationDateFormat() {

        return creationDateFormat;
    }


    /**
     * @param creationDateFormat the creationDateFormat to set
     */
    public void setCreationDateFormat(String creationDateFormat) {

        this.creationDateFormat = creationDateFormat;
    }

}

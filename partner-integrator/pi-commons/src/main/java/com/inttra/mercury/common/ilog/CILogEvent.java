package com.inttra.mercury.common.ilog;

import java.math.BigDecimal;
import java.util.Date;

// TODO: Auto-generated Javadoc

/**
 * The Class CILogEvent.
 *
 * @author RVK002
 */
public class CILogEvent {

    /**
     * The i log event id.
     */
    private BigDecimal iLogEventId;

    /**
     * The i log event type id.
     */
    private int iLogEventTypeId;

    /**
     * The i log status id.
     */
    private int iLogStatusId;

    /**
     * The comments.
     */
    private String comments;

    /**
     * The i log error code.
     */
    private BigDecimal iLogErrorCode;

    /**
     * The log archive.
     */
    private CILogPayload logArchive;


    private Date createdDate;
    private Date updatedDate;

    /**
     * Instantiates a new cI log event.
     *
     * @param iLogEventId the i log event id
     * @param eventType   the event type
     */
    public CILogEvent(NIEventType eventType) {
        this.iLogEventTypeId = eventType.getCode();
        this.iLogStatusId = NXLogStatus.Processing.getCode();
    }

    /**
     * Instantiates a new cI log event.
     *
     * @param eventTypeCode
     */
    public CILogEvent(int eventTypeCode) {
        this.iLogEventTypeId = eventTypeCode;
        this.iLogStatusId = NXLogStatus.Processing.getCode();
    }

    /**
     * Instantiates a new cI log event.
     *
     * @param iLogEventId the i log event id
     * @param eventType   the event type
     * @param logStatus   the log status
     */
    public CILogEvent(BigDecimal iLogEventId, NIEventType eventType, NXLogStatus logStatus) {
        this.iLogEventId = iLogEventId;
        this.iLogEventTypeId = eventType.getCode();
        this.iLogStatusId = logStatus.getCode();
    }

    /**
     * Gets the i log event id.
     *
     * @return the iLogEventId
     */
    public BigDecimal getLogEventId() {
        return iLogEventId;
    }

    /**
     * Sets the i log event id.
     *
     * @param iLogEventId the iLogEventId to set
     */
    public void setLogEventId(BigDecimal iLogEventId) {
        this.iLogEventId = iLogEventId;
    }

    /**
     * Gets the i log event type id.
     *
     * @return the iLogEventTypeId
     */
    public int getiLogEventTypeId() {
        return iLogEventTypeId;
    }

    /**
     * Sets the i log event type id.
     *
     * @param iLogEventTypeId the iLogEventTypeId to set
     */
    public void setLogEventTypeId(int iLogEventTypeId) {
        this.iLogEventTypeId = iLogEventTypeId;
    }

    /**
     * Gets the i log status id.
     *
     * @return the iLogStatusId
     */
    public int getLogStatusId() {
        return iLogStatusId;
    }

    /**
     * Sets the i log status id.
     *
     * @param iLogStatusId the iLogStatusId to set
     */
    public void setLogStatusId(int iLogStatusId) {
        this.iLogStatusId = iLogStatusId;
    }

    /**
     * Gets the comments.
     *
     * @return the comments
     */
    public String getComments() {
        return comments;
    }

    /**
     * Sets the comments.
     *
     * @param comments the comments to set
     */
    public void setComments(String comments) {
        this.comments = comments;
    }

    /**
     * Gets the i log error code.
     *
     * @return the iLogErrorCode
     */
    public BigDecimal getLogErrorCode() {
        return iLogErrorCode;
    }

    /**
     * Sets the i log error code.
     *
     * @param iLogErrorCode the iLogErrorCode to set
     */
    public void setLogErrorCode(BigDecimal iLogErrorCode) {
        this.iLogErrorCode = iLogErrorCode;
    }

    /**
     * @return the logArchive
     */
    public CILogPayload getLogArchive() {
        return logArchive;
    }

    /**
     * @param logArchive the logArchive to set
     */
    public void setLogArchive(CILogPayload logArchive) {
        this.logArchive = logArchive;
    }

    /**
     * @return the logArchive
     */
    public CILogPayload getNewLogArchive() {
        if (this.logArchive == null) {
            logArchive = new CILogPayload();
        }
        return logArchive;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public Date getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(Date updatedDate) {
        this.updatedDate = updatedDate;
    }
}

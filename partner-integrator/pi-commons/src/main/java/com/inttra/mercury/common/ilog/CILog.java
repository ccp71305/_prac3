package com.inttra.mercury.common.ilog;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// TODO: Auto-generated Javadoc

/**
 * The Class CILog.
 */
public class CILog {

    /**
     * The _i log id.
     */
    private BigDecimal iLogId;

    /**
     * The _i event list.
     */
    private List<CILogEvent> iEventList = new ArrayList<CILogEvent>();

    /**
     * The _event map.
     */
    private Map<NIEventType, CILogEvent> eventMap;

    /**
     * The data_feed_type_id.
     */
    private int dataFeedSubTypeId;

    /**
     * The guid.
     */
    private String guid;

    /**
     * The payload id.
     */
    private String payloadId;

    /**
     * The transaction id.
     */
    private BigDecimal recordId;

    /**
     * The ilog status id.
     */
    private int iLogStatusId;


    /**
     * Instantiates a new cI log.
     */
    public CILog() {
        this.iLogStatusId = NXLogStatus.Processing.getCode();
    }

    /**
     * Instantiates a new cI log.
     *
     * @param iLogId the i log id
     */
    public CILog(BigDecimal iLogId) {
        this.iLogId = iLogId;
        this.iLogStatusId = NXLogStatus.Processing.getCode();
    }

    /**
     * Gets the i log id.
     *
     * @return the iLogId
     */
    public BigDecimal getILogId() {
        return iLogId;
    }

    /**
     * Sets the i log id.
     *
     * @param iLogId the iLogId to set
     */
    public void setILogId(BigDecimal iLogId) {
        this.iLogId = iLogId;
    }

    /**
     * Gets the i event list.
     *
     * @return the iEventList
     */
    public List<CILogEvent> getEventList() {
        return iEventList;
    }

    /**
     * Sets the i event list.
     *
     * @param iEventList the iEventList to set
     */
    public void setEventList(List<CILogEvent> iEventList) {
        this.iEventList = iEventList;
    }

    /**
     * Gets the event map.
     *
     * @return the eventMap
     */
    public Map<NIEventType, CILogEvent> getEventMap() {
        return eventMap;
    }

    /**
     * Sets the event map.
     *
     * @param eventMap the eventMap to set
     */
    public void setEventMap(Map<NIEventType, CILogEvent> eventMap) {
        this.eventMap = eventMap;
    }

    /**
     * Gets the guid.
     *
     * @return the guid
     */
    public String getGuid() {
        return guid;
    }

    /**
     * Sets the guid.
     *
     * @param guid the guid to set
     */
    public void setGuid(String guid) {
        this.guid = guid;
    }

    /**
     * Gets the transaction id.
     *
     * @return the transactionId
     */
    public BigDecimal getRecordId() {
        return recordId;
    }

    /**
     * Sets the transaction id.
     *
     * @param transactionId the transactionId to set
     */
    public void setRecordId(BigDecimal recordId) {
        this.recordId = recordId;
    }


    /**
     * Gets the ilog status id.
     *
     * @return the ilogStatusId
     */
    public int getLogStatusId() {
        return iLogStatusId;
    }

    /**
     * Sets the ilog status id.
     *
     * @param ilogStatusId the ilogStatusId to set
     */
    public void setLogStatusId(int ilogStatusId) {
        this.iLogStatusId = ilogStatusId;
    }


    /**
     * Gets the data feed type id.
     *
     * @return the dataFeedTypeId
     */
    public int getDataFeedTypeId() {
        return dataFeedSubTypeId;
    }

    /**
     * Sets the data feed type id.
     *
     * @param dataFeedTypeId the dataFeedTypeId to set
     */
    public void setDataFeedTypeId(int dataFeedTypeId) {
        this.dataFeedSubTypeId = dataFeedTypeId;
    }

    /**
     * Gets the payload id.
     *
     * @return the payloadId
     */
    public String getPayloadId() {
        return payloadId;
    }

    /**
     * Sets the payload id.
     *
     * @param payloadId the payloadId to set
     */
    public void setPayloadId(String payloadId) {
        this.payloadId = payloadId;
    }

    public void clearEvents() {
        this.iEventList.clear();
    }
}

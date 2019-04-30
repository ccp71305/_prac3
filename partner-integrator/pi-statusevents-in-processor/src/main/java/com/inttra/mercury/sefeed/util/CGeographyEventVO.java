package com.inttra.mercury.sefeed.util;

import java.math.BigDecimal;

/**
 * The Class CGeographyEventVO.
 */
public class CGeographyEventVO {


    /**
     * The master data feed id.
     */
    BigDecimal masterDataFeedId;

    /**
     * The geography record id.
     */
    BigDecimal geographyRecordId;

    /**
     * Gets the master data feed id.
     *
     * @return the master data feed id
     */
    public BigDecimal getMasterDataFeedId() {

        return masterDataFeedId;
    }

    /**
     * Sets the master data feed id.
     *
     * @param masterDataFeedId the new master data feed id
     */
    public void setMasterDataFeedId(BigDecimal masterDataFeedId) {

        this.masterDataFeedId = masterDataFeedId;
    }

    /**
     * Gets the geography record id.
     *
     * @return the geography record id
     */
    public BigDecimal getGeographyRecordId() {

        return geographyRecordId;
    }

    /**
     * Sets the geography record id.
     *
     * @param geographyRecordId the new geography record id
     */
    public void setGeographyRecordId(BigDecimal geographyRecordId) {

        this.geographyRecordId = geographyRecordId;
    }

}

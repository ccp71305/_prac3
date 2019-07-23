package com.inttra.mercury.sifeed.util;

import java.math.BigDecimal;

/**
 * The Class CGeographyEventVO.
 */
public class CCompRelationVO {


    /**
     * The master data feed id.
     */
    BigDecimal masterDataFeedId;

    /**
     * The geography record id.
     */
    BigDecimal partnershipRecordId;

    public BigDecimal getMasterDataFeedId() {
        return masterDataFeedId;
    }

    public void setMasterDataFeedId(BigDecimal masterDataFeedId) {
        this.masterDataFeedId = masterDataFeedId;
    }

    public BigDecimal getPartnershipRecordId() {
        return partnershipRecordId;
    }

    public void setPartnershipRecordId(BigDecimal partnershipRecordId) {
        this.partnershipRecordId = partnershipRecordId;
    }


}

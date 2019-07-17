package com.inttra.mercury.sifeed.util;

import java.io.Serializable;
import java.util.List;

/**
 * The Class CSETransactionVO.
 */
public class CSETransactionVO implements Serializable {

    /**
     * The Constant serialVersionUID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * The matched core transactions.
     */
    private List<CTransactionVO> matchedCoreTransactions;

    /**
     * The parties with access.
     */
    private List<CPartiesWithAccessVO> partiesWithAccess;

    /**
     * The carriage.
     */
    private CCarriageVO carriage;

    /**
     * The location details.
     */
    private List<CLocationDetailsVO> locationDetails;

    /**
     * The details.
     */
    private CDetailsVO details;

    /**
     * Gets the matched core transactions.
     *
     * @return the matched core transactions
     */
    public List<CTransactionVO> getMatchedCoreTransactions() {
        return matchedCoreTransactions;
    }

    /**
     * Sets the matched core transactions.
     *
     * @param matchedCoreTransactions the new matched core transactions
     */
    public void setMatchedCoreTransactions(List<CTransactionVO> matchedCoreTransactions) {
        this.matchedCoreTransactions = matchedCoreTransactions;
    }

    /**
     * Gets the parties with access.
     *
     * @return the parties with access
     */
    public List<CPartiesWithAccessVO> getPartiesWithAccess() {
        return partiesWithAccess;
    }

    /**
     * Sets the parties with access.
     *
     * @param partiesWithAccess the new parties with access
     */
    public void setPartiesWithAccess(List<CPartiesWithAccessVO> partiesWithAccess) {
        this.partiesWithAccess = partiesWithAccess;
    }

    /**
     * Gets the carriage.
     *
     * @return the carriage
     */
    public CCarriageVO getCarriage() {
        return carriage;
    }

    /**
     * Sets the carriage.
     *
     * @param carriage the new carriage
     */
    public void setCarriage(CCarriageVO carriage) {
        this.carriage = carriage;
    }

    /**
     * Gets the location details.
     *
     * @return the location details
     */
    public List<CLocationDetailsVO> getLocationDetails() {
        return locationDetails;
    }

    /**
     * Sets the location details.
     *
     * @param locationDetails the new location details
     */
    public void setLocationDetails(List<CLocationDetailsVO> locationDetails) {
        this.locationDetails = locationDetails;
    }

    /**
     * Gets the details.
     *
     * @return the details
     */
    public CDetailsVO getDetails() {
        return details;
    }

    /**
     * Sets the details.
     *
     * @param details the new details
     */
    public void setDetails(CDetailsVO details) {
        this.details = details;
    }
}

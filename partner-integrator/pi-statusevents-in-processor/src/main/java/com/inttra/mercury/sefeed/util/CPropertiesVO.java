/**
 *
 */
package com.inttra.mercury.sefeed.util;

import java.io.Serializable;
import java.util.List;

/**
 * The Class CPropertiesVO.
 *
 * @author sja002
 */
public class CPropertiesVO implements Serializable {

    /**
     * The Constant serialVersionUID.
     */
    private static final long serialVersionUID = 994844807898731749L;

    /**
     * The bk transactions.
     */
    private List<CTransactionVO> bkTransactions;

    /**
     * The si transactions.
     */
    private List<CTransactionVO> siTransactions;

    /**
     * The parties.
     */
    private List<CPartiesWithAccessVO> parties;

    /**
     * The carriage.
     */
    private CCarriageVO carriage;

    /**
     * The location details.
     */
    private List<CLocationDetailsVO> locationDetails;

    /**
     * Gets the bk transactions.
     *
     * @return the bk transactions
     */
    public List<CTransactionVO> getBkTransactions() {
        return bkTransactions;
    }

    /**
     * Sets the bk transactions.
     *
     * @param bkTransactions the new bk transactions
     */
    public void setBkTransactions(List<CTransactionVO> bkTransactions) {
        this.bkTransactions = bkTransactions;
    }

    /**
     * Gets the si transactions.
     *
     * @return the si transactions
     */
    public List<CTransactionVO> getSiTransactions() {
        return siTransactions;
    }

    /**
     * Sets the si transactions.
     *
     * @param siTransactions the new si transactions
     */
    public void setSiTransactions(List<CTransactionVO> siTransactions) {
        this.siTransactions = siTransactions;
    }

    /**
     * Gets the parties.
     *
     * @return the parties
     */
    public List<CPartiesWithAccessVO> getParties() {
        return parties;
    }

    /**
     * Sets the parties.
     *
     * @param parties the new parties
     */
    public void setParties(List<CPartiesWithAccessVO> parties) {
        this.parties = parties;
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
}
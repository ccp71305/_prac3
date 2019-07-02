package com.inttra.mercury.sefeed.util;

import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * The Class CPartiesWithAccessVO.
 */
@EqualsAndHashCode
public class CPartiesWithAccessVO implements Serializable {

    /**
     * The Constant serialVersionUID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * The party identifier type.
     */
    private String partyIdentifierType;

    /**
     * The party identifier value.
     */
    private String partyIdentifierValue;

    /**
     * The party name.
     */
    private String partyName;

    /**
     * Gets the party identifier type.
     *
     * @return the party identifier type
     */
    public String getPartyIdentifierType() {
        return partyIdentifierType;
    }

    /**
     * Sets the party identifier type.
     *
     * @param partyIdentifierType the new party identifier type
     */
    public void setPartyIdentifierType(String partyIdentifierType) {
        this.partyIdentifierType = partyIdentifierType;
    }

    /**
     * Gets the party identifier value.
     *
     * @return the party identifier value
     */
    public String getPartyIdentifierValue() {
        return partyIdentifierValue;
    }

    /**
     * Sets the party identifier value.
     *
     * @param partyIdentifierValue the new party identifier value
     */
    public void setPartyIdentifierValue(String partyIdentifierValue) {
        this.partyIdentifierValue = partyIdentifierValue;
    }

    /**
     * Gets the party name.
     *
     * @return the party name
     */
    public String getPartyName() {
        return partyName;
    }

    /**
     * Sets the party name.
     *
     * @param partyName the new party name
     */
    public void setPartyName(String partyName) {
        this.partyName = partyName;
    }
}

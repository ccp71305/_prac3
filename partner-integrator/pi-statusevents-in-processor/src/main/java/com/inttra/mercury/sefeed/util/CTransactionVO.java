package com.inttra.mercury.sefeed.util;

import java.io.Serializable;

/**
 * The Class CTransactionVO.
 */
public class CTransactionVO implements Serializable {

    /**
     * The Constant serialVersionUID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * The type.
     */
    private String type;

    /**
     * The identifier type.
     */
    private String identifierType;

    /**
     * The identifier value.
     */
    private String identifierValue;

    /**
     * Gets the type.
     *
     * @return the type
     */
    public String getType() {
        return type;
    }

    /**
     * Sets the type.
     *
     * @param type the new type
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Gets the identifier type.
     *
     * @return the identifier type
     */
    public String getIdentifierType() {
        return identifierType;
    }

    /**
     * Sets the identifier type.
     *
     * @param identifierType the new identifier type
     */
    public void setIdentifierType(String identifierType) {
        this.identifierType = identifierType;
    }

    /**
     * Gets the identifier value.
     *
     * @return the identifier value
     */
    public String getIdentifierValue() {
        return identifierValue;
    }

    /**
     * Sets the identifier value.
     *
     * @param identifierValue the new identifier value
     */
    public void setIdentifierValue(String identifierValue) {
        this.identifierValue = identifierValue;
    }
}
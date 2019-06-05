/**
 *
 */
package com.inttra.mercury.sefeed.util;

import java.io.Serializable;

/**
 * The Class CContentVO.
 *
 * @author sja002
 */
public class CContentVO implements Serializable {

    /**
     * The Constant serialVersionUID.
     */
    private static final long serialVersionUID = -5223375280681058099L;

    private String carrierId;

    /**
     * The properties.
     */
    private CPropertiesVO properties;

    /**
     * The details.
     */
    private CDetailsVO details;

    /**
     * Gets the properties.
     *
     * @return the properties
     */
    public CPropertiesVO getProperties() {
        return properties;
    }

    /**
     * Sets the properties.
     *
     * @param properties the new properties
     */
    public void setProperties(CPropertiesVO properties) {
        this.properties = properties;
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

    public String getCarrierId() {
        return carrierId;
    }

    public void setCarrierId(String carrierId) {
        this.carrierId = carrierId;
    }
}
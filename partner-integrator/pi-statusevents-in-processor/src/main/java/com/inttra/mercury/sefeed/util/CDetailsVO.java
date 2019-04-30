package com.inttra.mercury.sefeed.util;

import java.io.Serializable;

/**
 * The Class CDetailsVO.
 */
public class CDetailsVO implements Serializable {

    /**
     * The Constant serialVersionUID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * The event details.
     */
    private CEventDetailsVO eventDetails;

    /**
     * The equipment identifier.
     */
    private String equipmentIdentifier;

    /**
     * The equipment size code type.
     */
    private String equipmentSizeCodeType;

    /**
     * The equipment size code value.
     */
    private String equipmentSizeCodeValue;

    /**
     * The equipment size description.
     */
    private String equipmentSizeDescription;

    /**
     * The full indicator.
     */
    private String fullIndicator;

    /**
     * Gets the event details.
     *
     * @return the event details
     */
    public CEventDetailsVO getEventDetails() {
        return eventDetails;
    }

    /**
     * Sets the event details.
     *
     * @param eventDetails the new event details
     */
    public void setEventDetails(CEventDetailsVO eventDetails) {
        this.eventDetails = eventDetails;
    }

    /**
     * Gets the equipment identifier.
     *
     * @return the equipment identifier
     */
    public String getEquipmentIdentifier() {
        return equipmentIdentifier;
    }

    /**
     * Sets the equipment identifier.
     *
     * @param equipmentIdentifier the new equipment identifier
     */
    public void setEquipmentIdentifier(String equipmentIdentifier) {
        this.equipmentIdentifier = equipmentIdentifier;
    }

    /**
     * Gets the equipment size code type.
     *
     * @return the equipment size code type
     */
    public String getEquipmentSizeCodeType() {
        return equipmentSizeCodeType;
    }

    /**
     * Sets the equipment size code type.
     *
     * @param equipmentSizeCodeType the new equipment size code type
     */
    public void setEquipmentSizeCodeType(String equipmentSizeCodeType) {
        this.equipmentSizeCodeType = equipmentSizeCodeType;
    }

    /**
     * Gets the equipment size code value.
     *
     * @return the equipment size code value
     */
    public String getEquipmentSizeCodeValue() {
        return equipmentSizeCodeValue;
    }

    /**
     * Sets the equipment size code value.
     *
     * @param equipmentSizeCodeValue the new equipment size code value
     */
    public void setEquipmentSizeCodeValue(String equipmentSizeCodeValue) {
        this.equipmentSizeCodeValue = equipmentSizeCodeValue;
    }

    /**
     * Gets the equipment size description.
     *
     * @return the equipment size description
     */
    public String getEquipmentSizeDescription() {
        return equipmentSizeDescription;
    }

    /**
     * Sets the equipment size description.
     *
     * @param equipmentSizeDescription the new equipment size description
     */
    public void setEquipmentSizeDescription(String equipmentSizeDescription) {
        this.equipmentSizeDescription = equipmentSizeDescription;
    }

    /**
     * Gets the full indicator.
     *
     * @return the full indicator
     */
    public String getFullIndicator() {
        return fullIndicator;
    }

    /**
     * Sets the full indicator.
     *
     * @param fullIndicator the new full indicator
     */
    public void setFullIndicator(String fullIndicator) {
        this.fullIndicator = fullIndicator;
    }
}
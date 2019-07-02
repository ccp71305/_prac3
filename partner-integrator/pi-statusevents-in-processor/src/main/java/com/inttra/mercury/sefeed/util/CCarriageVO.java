package com.inttra.mercury.sefeed.util;

import java.io.Serializable;

/**
 * The Class CCarriageVO.
 */
public class CCarriageVO implements Serializable {

    /**
     * The Constant serialVersionUID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * The transport stage.
     */
    private String transportStage;

    /**
     * The carrier scac.
     */
    private String carrierSCAC;

    /**
     * The carriage mode.
     */
    private String carriageMode;

    /**
     * The vessel name.
     */
    private String vesselName;

    /**
     * The lloyds code.
     */
    private String lloydsCode;

    /**
     * The vessel flag country code type.
     */
    private String vesselFlagCountryCodeType = "ISO";

    /**
     * The vessel flag country code value.
     */
    private String vesselFlagCountryCodeValue;

    /**
     * The conveyance number.
     */
    private String conveyanceNumber;

    /**
     * Gets the transport stage.
     *
     * @return the transport stage
     */
    public String getTransportStage() {
        return transportStage;
    }

    /**
     * Sets the transport stage.
     *
     * @param transportStage the new transport stage
     */
    public void setTransportStage(String transportStage) {
        this.transportStage = transportStage;
    }

    /**
     * Gets the carrier scac.
     *
     * @return the carrier scac
     */
    public String getCarrierSCAC() {
        return carrierSCAC;
    }

    /**
     * Sets the carrier scac.
     *
     * @param carrierSCAC the new carrier scac
     */
    public void setCarrierSCAC(String carrierSCAC) {
        this.carrierSCAC = carrierSCAC;
    }

    /**
     * Gets the carriage mode.
     *
     * @return the carriage mode
     */
    public String getCarriageMode() {
        return carriageMode;
    }

    /**
     * Sets the carriage mode.
     *
     * @param carriageMode the new carriage mode
     */
    public void setCarriageMode(String carriageMode) {
        this.carriageMode = carriageMode;
    }

    /**
     * Gets the vessel name.
     *
     * @return the vessel name
     */
    public String getVesselName() {
        return vesselName;
    }

    /**
     * Sets the vessel name.
     *
     * @param vesselName the new vessel name
     */
    public void setVesselName(String vesselName) {
        this.vesselName = vesselName;
    }

    /**
     * Gets the lloyds code.
     *
     * @return the lloyds code
     */
    public String getLloydsCode() {
        return lloydsCode;
    }

    /**
     * Sets the lloyds code.
     *
     * @param lloydsCode the new lloyds code
     */
    public void setLloydsCode(String lloydsCode) {
        this.lloydsCode = lloydsCode;
    }

    /**
     * Gets the vessel flag country code type.
     *
     * @return the vessel flag country code type
     */
    public String getVesselFlagCountryCodeType() {
        return vesselFlagCountryCodeType;
    }

    /**
     * Sets the vessel flag country code type.
     *
     * @param vesselFlagCountryCodeType the new vessel flag country code type
     */
    public void setVesselFlagCountryCodeType(String vesselFlagCountryCodeType) {
        this.vesselFlagCountryCodeType = vesselFlagCountryCodeType;
    }

    /**
     * Gets the vessel flag country code value.
     *
     * @return the vessel flag country code value
     */
    public String getVesselFlagCountryCodeValue() {
        return vesselFlagCountryCodeValue;
    }

    /**
     * Sets the vessel flag country code value.
     *
     * @param vesselFlagCountryCodeValue the new vessel flag country code value
     */
    public void setVesselFlagCountryCodeValue(String vesselFlagCountryCodeValue) {
        this.vesselFlagCountryCodeValue = vesselFlagCountryCodeValue;
    }

    /**
     * Gets the conveyance number.
     *
     * @return the conveyance number
     */
    public String getConveyanceNumber() {
        return conveyanceNumber;
    }

    /**
     * Sets the conveyance number.
     *
     * @param conveyanceNumber the new conveyance number
     */
    public void setConveyanceNumber(String conveyanceNumber) {
        this.conveyanceNumber = conveyanceNumber;
    }
}
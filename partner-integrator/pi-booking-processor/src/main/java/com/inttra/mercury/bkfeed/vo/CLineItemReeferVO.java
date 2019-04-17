package com.inttra.mercury.bkfeed.vo;

import java.util.List;

/**
 * The class for holding LineItem Reefer details.
 */
public class CLineItemReeferVO {

    /**
     * The line item number.
     */
    private Integer lineItemNumber;

    /**
     * The temperature uom.
     */
    private String temperatureUOM;

    /**
     * The temperature.
     */
    private String temperature;

    /**
     * The vent setting.
     */
    private String ventSetting;

    /**
     * The air flow.
     */
    private String airFlow;

    /**
     * The air flow uom.
     */
    private String airFlowUOM;

    /**
     * The humidification requested.
     */
    private String humidificationRequested;

    /**
     * The percent humidity.
     */
    private String percentHumidity;

    /**
     * The percent humidity uom.
     */
    private String percentHumidityUOM;

    /**
     * The genset requested.
     */
    private String gensetRequested;

    /**
     * The controlled atmosphere requested.
     */
    private String controlledAtmosphereRequested;

    /**
     * The atmosphere settings.
     */
    private List<CAtmosphereSettingsVO> atmosphereSettings;

    /**
     * The temperature instruction.
     */
    private String temperatureInstruction;

    /**
     * Gets the line item number.
     *
     * @return the line item number
     */
    public Integer getLineItemNumber() {
        return lineItemNumber;
    }

    /**
     * Sets the line item number.
     *
     * @param lineItemNumber the new line item number
     */
    public void setLineItemNumber(Integer lineItemNumber) {
        this.lineItemNumber = lineItemNumber;
    }

    /**
     * Gets the temperature uom.
     *
     * @return the temperature uom
     */
    public String getTemperatureUOM() {
        return temperatureUOM;
    }

    /**
     * Sets the temperature uom.
     *
     * @param temperatureUOM the new temperature uom
     */
    public void setTemperatureUOM(String temperatureUOM) {
        this.temperatureUOM = temperatureUOM;
    }

    /**
     * Gets the temperature.
     *
     * @return the temperature
     */
    public String getTemperature() {
        return temperature;
    }

    /**
     * Sets the temperature.
     *
     * @param temperature the new temperature
     */
    public void setTemperature(String temperature) {
        this.temperature = temperature;
    }

    /**
     * Gets the vent setting.
     *
     * @return the vent setting
     */
    public String getVentSetting() {
        return ventSetting;
    }

    /**
     * Sets the vent setting.
     *
     * @param ventSetting the new vent setting
     */
    public void setVentSetting(String ventSetting) {
        this.ventSetting = ventSetting;
    }

    /**
     * Gets the air flow.
     *
     * @return the air flow
     */
    public String getAirFlow() {
        return airFlow;
    }

    /**
     * Sets the air flow.
     *
     * @param airFlow the new air flow
     */
    public void setAirFlow(String airFlow) {
        this.airFlow = airFlow;
    }

    /**
     * Gets the air flow uom.
     *
     * @return the air flow uom
     */
    public String getAirFlowUOM() {
        return airFlowUOM;
    }

    /**
     * Sets the air flow uom.
     *
     * @param airFlowUOM the new air flow uom
     */
    public void setAirFlowUOM(String airFlowUOM) {
        this.airFlowUOM = airFlowUOM;
    }

    /**
     * Gets the humidification requested.
     *
     * @return the humidification requested
     */
    public String getHumidificationRequested() {
        return humidificationRequested;
    }

    /**
     * Sets the humidification requested.
     *
     * @param humidificationRequested the new humidification requested
     */
    public void setHumidificationRequested(String humidificationRequested) {
        this.humidificationRequested = humidificationRequested;
    }

    /**
     * Gets the percent humidity.
     *
     * @return the percent humidity
     */
    public String getPercentHumidity() {
        return percentHumidity;
    }

    /**
     * Sets the percent humidity.
     *
     * @param percentHumidity the new percent humidity
     */
    public void setPercentHumidity(String percentHumidity) {
        this.percentHumidity = percentHumidity;
    }

    /**
     * Gets the percent humidity uom.
     *
     * @return the percent humidity uom
     */
    public String getPercentHumidityUOM() {
        return percentHumidityUOM;
    }

    /**
     * Sets the percent humidity uom.
     *
     * @param percentHumidityUOM the new percent humidity uom
     */
    public void setPercentHumidityUOM(String percentHumidityUOM) {
        this.percentHumidityUOM = percentHumidityUOM;
    }

    /**
     * Gets the genset requested.
     *
     * @return the genset requested
     */
    public String getGensetRequested() {
        return gensetRequested;
    }

    /**
     * Sets the genset requested.
     *
     * @param gensetRequested the new genset requested
     */
    public void setGensetRequested(String gensetRequested) {
        this.gensetRequested = gensetRequested;
    }

    /**
     * Gets the controlled atmosphere requested.
     *
     * @return the controlled atmosphere requested
     */
    public String getControlledAtmosphereRequested() {
        return controlledAtmosphereRequested;
    }

    /**
     * Sets the controlled atmosphere requested.
     *
     * @param controlledAtmosphereRequested the new controlled atmosphere requested
     */
    public void setControlledAtmosphereRequested(
            String controlledAtmosphereRequested) {
        this.controlledAtmosphereRequested = controlledAtmosphereRequested;
    }

    /**
     * Gets the atmosphere settings.
     *
     * @return the atmosphere settings
     */
    public List<CAtmosphereSettingsVO> getAtmosphereSettings() {
        return atmosphereSettings;
    }

    /**
     * Sets the atmosphere settings.
     *
     * @param atmosphereSettings the new atmosphere settings
     */
    public void setAtmosphereSettings(List<CAtmosphereSettingsVO> atmosphereSettings) {
        this.atmosphereSettings = atmosphereSettings;
    }

    /**
     * Gets the temperature instruction.
     *
     * @return the temperature instruction
     */
    public String getTemperatureInstruction() {
        return temperatureInstruction;
    }

    /**
     * Sets the temperature instruction.
     *
     * @param temperatureInstruction the new temperature instruction
     */
    public void setTemperatureInstruction(String temperatureInstruction) {
        this.temperatureInstruction = temperatureInstruction;
    }
}

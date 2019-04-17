package com.inttra.mercury.bkfeed.vo;

/**
 * Value object class for Reefer atmosphere settings
 *
 * @author ini002
 */
public class CAtmosphereSettingsVO {

    private String gas;
    private String level;
    private String UOM;

    public String getGas() {
        return gas;
    }

    public void setGas(String gas) {
        this.gas = gas;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getUOM() {
        return UOM;
    }

    public void setUOM(String uOM) {
        UOM = uOM;
    }


}

package com.inttra.mercury.sefeed.util;


public class CSIPackageDescVO {

    String description;
    Integer packageTypeId;
    String edifactCode;
    String ansiCode;


    /**
     * @return the description
     */
    public String getDescription() {

        return description;
    }


    /**
     * @param description the description to set
     */
    public void setDescription(String description) {

        this.description = description;
    }


    /**
     * Gets the package type id.
     *
     * @return the package type id
     */
    public Integer getPackageTypeId() {

        return packageTypeId;
    }


    /**
     * Sets the package type id.
     *
     * @param packageTypeId the new package type id
     */
    public void setPackageTypeId(Integer packageTypeId) {

        this.packageTypeId = packageTypeId;
    }


    /**
     * @return the edifactCode
     */
    public String getEdifactCode() {

        return edifactCode;
    }


    /**
     * @param edifactCode the edifactCode to set
     */
    public void setEdifactCode(String edifactCode) {

        this.edifactCode = edifactCode;
    }


    /**
     * @return the ansiCode
     */
    public String getAnsiCode() {

        return ansiCode;
    }


    /**
     * @param ansiCode the ansiCode to set
     */
    public void setAnsiCode(String ansiCode) {

        this.ansiCode = ansiCode;
    }
}

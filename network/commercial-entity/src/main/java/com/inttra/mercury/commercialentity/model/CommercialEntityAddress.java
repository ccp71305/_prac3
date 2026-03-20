package com.inttra.mercury.commercialentity.model;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CommercialEntityAddress {

    private Integer id;
    private String street;
    private String city;
    private String stateProvinceSubdivision;
    private String postalCode;
    private String country;
    private String addressType;
    private boolean isPrimary;
    private String createdBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdOn;
    private String updatedBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date updatedOn;

    @JsonProperty("isPrimary")
    public boolean getIsPrimary() {
        return isPrimary;
    }

    @JsonProperty("isPrimary")
    public void setIsPrimary(boolean isPrimary) {
        this.isPrimary = isPrimary;
    }

    @JsonIgnore
    public boolean isPrimary() {
        return isPrimary;
    }

    @JsonIgnore
    public void setPrimary(boolean primary) {
        this.isPrimary = primary;
    }

    
    
}

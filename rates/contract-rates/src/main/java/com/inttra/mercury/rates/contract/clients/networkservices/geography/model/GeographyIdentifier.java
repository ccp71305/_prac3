package com.inttra.mercury.rates.contract.clients.networkservices.geography.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * This class defines the identifiers that can be used with a Geography class
 * Removed generic ENUM definition for "type" field, as the values for this field are controlled by another applications.
 * Changes in values may cause this application to to fail.
 * For this reason, "type" field is defined as a String.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeographyIdentifier implements Serializable {

    private int id;
    private String type;
    private String value;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date effectiveFromUtc;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date effectiveUntilUtc;

    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date statusDateUtc;
    private String statusBy;

}

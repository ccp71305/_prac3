package com.inttra.mercury.bl.networkservices.participant.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Address {

    public enum AddressType {Primary}

    private int id;

    private AddressType type;

    private String street1;

    private String street2;

    private String street3;

    private String postalCode;

    private String city;

    private String subdivision;

    private String country;

    private String latitude;

    private String longitude;

    private String geoLocationId;

    private String url;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    private String lastModifiedBy;

}

package com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;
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

    @Size(max = 40)
    private String street1;

    @Size(max = 40)
    private String street2;

    @Size(max = 40)
    private String street3;

    @Size(max = 17)
    private String postalCode;

    @Size(max = 256)
    private String city;

    @Size(max = 70)
    private String subdivision;

    @Size(max = 70)
    private String country;

    private String latitude;

    private String longitude;

    @Size(max = 35)
    private String geoLocationId;

    @Size(max = 256)
    private String url;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    @Size(max = 35)
    private String lastModifiedBy;

}

package com.inttra.mercury.networkparticipant.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Strings;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Date;
import java.util.stream.Collectors;


/**
 * Represents Address of a Network Participant
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties({"networkParticipantId"})
public class Address {

    public enum AddressType {Primary}

    private int id;

    @JsonIgnore
    private int networkParticipantId;

    private AddressType type;

    @Size(min=1,max = 40,message = "Street1 size must be between 1 and  40")
    private String street1;

    @Size(max = 40, message = "Street2 size must be between 0 and  40")
    private String street2;

    @Size(max = 40,message = "Street3 size must be between 0 and  40")
    private String street3;

    @Size(min=1,max = 17,message = "Postal Code size must be between 1 and 17")
    private String postalCode;

    // City has a max of 70 characters in Legacy DB.
    @Size(max = 70, message = "City {jakarta.validation.constraints.Size.message}")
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

    @Override
    public String toString() {
        return Arrays.asList(street1, street2, street3, postalCode, city, subdivision, country)
                .stream()
                .filter(x -> !Strings.isNullOrEmpty(x))
                .collect(Collectors.joining(", "));
    }

}

package com.inttra.mercury.networkparticipant.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.util.Date;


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

    private int id;

    @JsonIgnore
    private int networkParticipantId;

    @Size(max = 35)
    private String type;

    @Size(max = 35)
    private String street1;

    @Size(max = 35)
    private String street2;

    @Size(max = 35)
    private String street3;

    @Size(max = 35)
    private String street4;

    @Size(max = 35)
    private String city;

    @Size(max = 35)
    private String subdivision;

    @Size(max = 35)
    private String country;

    private String latitude;

    private String longitude;

    @Size(max = 35)
    private String geoLocationId;

    @Size(max = 256)
    private String url;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    @Size(max = 35)
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDateUtc;

    @Size(max = 35)
    private String lastModifiedBy;

}

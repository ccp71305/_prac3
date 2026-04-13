package com.inttra.mercury.alliancepartner.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AlliancePartner {

    private Integer id;
    private String alliancePartnerName;
    private String alliancePartnerType;
    private NetworkParticipant networkParticipant;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdOn;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date updatedOn;

    private String createdBy;
    private String updatedBy;

    private List<NetworkParticipant> associatedNetworkParticipants;
}

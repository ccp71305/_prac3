package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.networkservices.participant.model.Address;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBDocument
@Builder
public class NetworkParticipant {

    private int id;

    private String name;

    private String name1;

    private String name2;

    private String inttraCompanyId;

    private Integer globalParentId;

    private List<Address> address;

    private NetworkContact contact;

    private String scacCode;

    private List<ParticipantModule> moduleStatus;
    
    //Sales Force Global ID not the same as GlobalParentID
    private String globalId;

    public NetworkParticipant(int id, String name, String inttraCompanyId, Integer globalParentId) {
        this.id = id;
        this.name = name;
        this.inttraCompanyId = inttraCompanyId;
        this.globalParentId = globalParentId;
        this.address = new ArrayList<>();
    }
}

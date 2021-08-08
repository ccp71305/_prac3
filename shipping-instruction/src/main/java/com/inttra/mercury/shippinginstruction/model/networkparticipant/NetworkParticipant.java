package com.inttra.mercury.shippinginstruction.model.networkparticipant;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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

    private String scacCode;

    //Sales Force Global ID not the same as GlobalParentID
    private String globalId;

}

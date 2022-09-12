package com.inttra.mercury.connections.model.carrierconnections;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.connections.model.connectionrules.DataField;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBTable(tableName = "connections_request")
public class CarrierConnectionRequest {

    private String requestId;

    private String requestType;

    private int customerNetworkParticipantId;

    private int carrierNetworkParticipantId;

    private List<DataField> fields;

    private List<ModuleType> modules;

    private boolean sendNotification;

    private List<String> notificationEmailAddresses;

}

package com.inttra.mercury.cargo.visibility.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransactionParty {

    @JsonProperty
    private String partyRole;

    @JsonProperty
    private String partyINTTRACompanyId;

    @JsonProperty
    private String partyAlias;

    @JsonProperty
    @DynamoDBIgnore
    private String partyName;

    @JsonProperty
    private String partyName1;

    @JsonProperty
    private String partyName2;

    @JsonProperty
    private String dunsNumber;

    @JsonProperty
    private String passThroughCode;

    @JsonProperty
    private Address address;

    private String partyResolvedAlias;

    @JsonIgnore
    private String partyScac;
}

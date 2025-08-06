package com.inttra.mercury.webbl.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.webbl.model.types.CompanyPartyType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionParty {

    private CompanyPartyType partyRole;

    private String partyINTTRACompanyId;

    private String partyAlias;

    private String partyName;

    private String address;

    private List<Contact> contacts = new ArrayList<>();

    private List<Charge> charges = new ArrayList<>();

    private String partyScac;
}

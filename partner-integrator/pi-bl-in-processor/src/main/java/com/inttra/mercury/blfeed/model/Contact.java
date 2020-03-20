package com.inttra.mercury.blfeed.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.blfeed.model.types.ContactType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

//import com.inttra.mercury.blfeed.util.StringListPattern;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
public class Contact {

    private String name;

    private ContactType contactType;

    private List<String> phones = new ArrayList<>();

    private List<String> faxes = new ArrayList<>();

    private List<String> emails = new ArrayList<>();

}

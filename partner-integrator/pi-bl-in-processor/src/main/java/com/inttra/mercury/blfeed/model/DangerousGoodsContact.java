package com.inttra.mercury.blfeed.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@JsonIgnoreProperties(ignoreUnknown = true)
public class DangerousGoodsContact {
    private String name;

    private String contactType;

    private List<String> phones = new ArrayList<>();

}

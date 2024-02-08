package com.inttra.mercury.subscriptions.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class Customization {

    @NotNull
    @DynamoDBAttribute
    boolean enabled;

    @NotNull
    @DynamoDBAttribute
    String name;
    
    @DynamoDBAttribute
    List<String> carrierSCACs;
}

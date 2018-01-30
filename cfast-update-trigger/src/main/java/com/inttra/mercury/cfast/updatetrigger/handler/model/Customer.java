package com.inttra.mercury.cfast.updatetrigger.handler.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class Customer {

    public static final String CUSTOMER_ID = "customerKey";

    @DynamoDBHashKey
    private String customerKey;

    public Customer(String customerKey) {
        this.customerKey = customerKey;
    }
}
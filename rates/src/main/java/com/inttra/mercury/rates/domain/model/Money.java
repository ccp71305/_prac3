package com.inttra.mercury.rates.domain.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class Money {
    private double amount;
    private String currency;

    public static Money ZERO = new Money(0, Currency.USD.name());
}

package com.inttra.mercury.shipment.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.NoArgsConstructor;

/**
 *
 *
 */
@NoArgsConstructor
@DynamoDBDocument
public class BookingContainerModel {

    @DynamoDBAttribute(attributeName = "Container Number")
    private String containerNumber;

    @DynamoDBAttribute(attributeName = "Container Profile Code")
    private String containerProfileCode;

    public String getContainerNumber() {
        return containerNumber;
    }

    public void setContainerNumber(String containerNumber) {
        this.containerNumber = containerNumber;
    }

    public String getContainerProfileCode() {
        return containerProfileCode;
    }

    public void setContainerProfileCode(String containerProfileCode) {
        this.containerProfileCode = containerProfileCode;
    }

}

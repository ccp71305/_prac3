package com.inttra.mercury.shipment.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import java.util.List;
import lombok.NoArgsConstructor;

/**
 *
 *
 */
@NoArgsConstructor
@DynamoDBDocument
public class SiContainerModel {

    @DynamoDBAttribute(attributeName = "containerNumber")
    private String containerNumber;

    @DynamoDBAttribute(attributeName = "containerProfileCode")
    private String containerProfileCode;

    @DynamoDBAttribute(attributeName = "cargos")
    private List<SiCargoModel> cargo;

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

    public List<SiCargoModel> getCargo() {
        return cargo;
    }

    public void setCargo(List<SiCargoModel> cargo) {
        this.cargo = cargo;
    }

}

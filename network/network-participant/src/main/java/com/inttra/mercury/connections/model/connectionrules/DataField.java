package com.inttra.mercury.connections.model.connectionrules;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import com.inttra.mercury.connections.model.FieldIdentifier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@DynamoDBDocument
@JsonIgnoreProperties(ignoreUnknown = true)
public class DataField extends FieldIdentifier<DataField> {

    private String fieldName;
    private String displayName;

    @DynamoDBTypeConvertedEnum
    private DataFieldType fieldType;

    @DynamoDBTypeConvertedEnum
    private DataFieldRequiredType isRequired;
    private String validationRegex;
    private String errorText;
    private int order;


    @JsonIgnore
    @DynamoDBIgnore
    public final static DataField BOOKING_NUMBER = DataField.builder()
            .fieldName("bookingNumber")
            .displayName("Booking Number")
            .fieldType(DataFieldType.Static)
            .order(1)
            .build();

    @JsonIgnore
    @DynamoDBIgnore
    public final static DataField TEU_VOLUME = DataField.builder()
            .fieldName("teuVolume")
            .displayName("Annual Shipments in TEU")
            .fieldType(DataFieldType.Static)
            .order(2)
            .build();

    @JsonIgnore
    @DynamoDBIgnore
    public final static DataField CONTRACT_NUMBER = DataField.builder()
            .fieldName("contractNumber")
            .displayName("Contract Number")
            .fieldType(DataFieldType.Static)
            .order(3)
            .build();

    @JsonIgnore
    @DynamoDBIgnore
    public final static DataField CUSTOMER_NUMBER = DataField.builder()
            .fieldName("customerNumber")
            .displayName("Customer Number")
            .fieldType(DataFieldType.Static)
            .order(4)
            .build();

    @JsonIgnore
    @DynamoDBIgnore
    public final static DataField BILL_OF_LADING_NUMBER = DataField.builder()
            .fieldName("blNumber")
            .displayName("B/L Number")
            .fieldType(DataFieldType.Static)
            .order(5)
            .build();

    @JsonIgnore
    @DynamoDBIgnore
    @Override
    public boolean hasSameIdentifier(DataField dataFieldToCompare) {
        if(dataFieldToCompare != null) {
            return this.fieldName.equals(dataFieldToCompare.getFieldName())
                    && this.displayName.equals(dataFieldToCompare.getDisplayName())
                    && this.fieldType == dataFieldToCompare.getFieldType();
        }
        return false;
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public String toString() {
        return String.format("DisplayName: %s, IsRequired: %s, Order: %s",
                Strings.nullToEmpty(this.displayName), this.isRequired == null ? "" : this.isRequired.name(), this.order);
    }
}

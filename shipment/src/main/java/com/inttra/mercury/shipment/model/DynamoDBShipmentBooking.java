package com.inttra.mercury.shipment.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import static java.util.stream.Collectors.joining;
import java.util.stream.Stream;
import javax.validation.constraints.NotNull;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@DynamoDBTable(tableName = "booking")
public class DynamoDBShipmentBooking implements DynamoHashKey<String> {

    public static final String INTTRA_COMPANY_ID_BL_INDEX_NAME = "billOfLadingNumberIndex";

    @NotNull
    @DynamoDBAttribute(attributeName = "Carrier ID")
    private String carrierId; // part of hashKey

    @NotNull
    @DynamoDBAttribute(attributeName = "Bill of Lading Number")
    @DynamoDBIndexHashKey(globalSecondaryIndexName = INTTRA_COMPANY_ID_BL_INDEX_NAME)
    private String billOfLading; // part of hashKey

    @NotNull
    @DynamoDBAttribute(attributeName = "Original Booking ID")
    private String bookingId; // part of hashKey

    @DynamoDBAttribute(attributeName = "Shipment ID")
    private String shipmentId;

//    @DynamoDBAttribute(attributeName = "Cargos")
//    @DynamoDBTypeConverted(converter= StringparamsTypeConverter.class)
//    private List<BookingCargoModel> cargos;
//
//    @DynamoDBAttribute(attributeName = "Containers")
//    private List<BookingContainerModel> containers;
//
//    @DynamoDBAttribute(attributeName = "Legs")
//    private List<BookingLegModel> legs;
    @DynamoDBAttribute(attributeName = "Carrier Name")
    private String CarrierName;

    @DynamoDBAttribute(attributeName = "Current Status")
    private String currentStatus;

    @DynamoDBAttribute(attributeName = "Creation Date")
    private String creationDate;

    @DynamoDBAttribute(attributeName = "Move Type")
    private String moveType;

    @DynamoDBAttribute(attributeName = "Ocbn Number")
    private String ocbnNumber;

    @DynamoDBAttribute(attributeName = "Source")
    private String source;

    @DynamoDBAttribute(attributeName = "Version Date")
    private String versionDate;

    @JsonIgnore
    @DynamoDBHashKey(attributeName = "hashKey")
    @Override
    public String getHashKey() {
        return Stream.of(carrierId, billOfLading, bookingId)
                .map(s -> s == null ? "" : s)
                .collect(joining(KEY_SPLITTER));
    }

    @Override
    public void setHashKey(String hashKey) {
        final String[] keys = hashKey.split("\\" + KEY_SPLITTER);
        this.setCarrierId(keys[0]);
        this.setBillOfLading(keys[1]);
        this.setBookingId(keys[2]);
    }

//    @JsonIgnore
//    @DynamoDBAttribute(attributeName = "carrierIdBl")
//    @DynamoDBIndexHashKey(globalSecondaryIndexName = INTTRA_COMPANY_ID_BL_INDEX_NAME)
//    public String getBlScacKey() {
//        return Stream.of(carrierId, billOfLading)
//                .map(s -> s == null ? "" : s)
//                .collect(joining(KEY_SPLITTER));
//    }
//    public void setBlScacKey(String hashKey) {
//        final String[] keys = hashKey.split("\\" + KEY_SPLITTER);
//        this.setCarrierId(keys[0]);
//        this.setBillOfLading(keys[1]);
//    }
    public String getCarrierId() {
        return carrierId;
    }

    public void setCarrierId(String carrierId) {
        this.carrierId = carrierId;
    }

    public String getBillOfLading() {
        return billOfLading;
    }

    public void setBillOfLading(String billOfLading) {
        this.billOfLading = billOfLading;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getShipmentId() {
        return shipmentId;
    }

    public void setShipmentId(String shipmentId) {
        this.shipmentId = shipmentId;
    }

//    public List<BookingCargoModel> getCargos() {
//        return cargos;
//    }
//
//    public void setCargos(List<BookingCargoModel> cargos) {
//        this.cargos = cargos;
//    }
//
//    public List<BookingContainerModel> getContainers() {
//        return containers;
//    }
//
//    public void setContainers(List<BookingContainerModel> containers) {
//        this.containers = containers;
//    }
//
//    public List<BookingLegModel> getLegs() {
//        return legs;
//    }
//
//    public void setLegs(List<BookingLegModel> legs) {
//        this.legs = legs;
//    }
    public String getCarrierName() {
        return CarrierName;
    }

    public void setCarrierName(String CarrierName) {
        this.CarrierName = CarrierName;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(String currentStatus) {
        this.currentStatus = currentStatus;
    }

    public String getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(String creationDate) {
        this.creationDate = creationDate;
    }

    public String getMoveType() {
        return moveType;
    }

    public void setMoveType(String moveType) {
        this.moveType = moveType;
    }

    public String getOcbnNumber() {
        return ocbnNumber;
    }

    public void setOcbnNumber(String ocbnNumber) {
        this.ocbnNumber = ocbnNumber;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getVersionDate() {
        return versionDate;
    }

    public void setVersionDate(String versionDate) {
        this.versionDate = versionDate;
    }
}


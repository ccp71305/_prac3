package com.inttra.mercury.shipment.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import java.util.List;
import static java.util.stream.Collectors.joining;
import java.util.stream.Stream;
import javax.validation.constraints.NotNull;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@DynamoDBTable(tableName = "booking")
public class DynamoDBShipmentBooking implements DynamoHashKey<String> {

    public static final String TABLE_NAME = "booking";
    public static final String INTTRA_COMPANY_ID_BL_INDEX_NAME = "inttraCompanyIdBillOfLadingIndex";

    @NotNull
    @DynamoDBAttribute(attributeName = "inttraCompanyId")
    private String inttraCompanyId; // part of hashKey

    @NotNull
    @DynamoDBAttribute(attributeName = "billOfLadingNumber")
    private String billOfLading; // part of hashKey

    @NotNull
    @DynamoDBAttribute(attributeName = "originalBookingId")
    private String bookingId; // part of hashKey

    @DynamoDBAttribute(attributeName = "placeOfReceipt")
    private BookingLocationModel placeOfReceipt;

    @DynamoDBAttribute(attributeName = "placeOfDelivery")
    private BookingLocationModel placeOfDelivery;

    @DynamoDBAttribute(attributeName = "cargos")
    private List<BookingCargoModel> cargos;

    @DynamoDBAttribute(attributeName = "containers")
    private List<BookingContainerModel> containers;

    @DynamoDBAttribute(attributeName = "legs")
    private List<BookingLegModel> legs;

    @DynamoDBAttribute(attributeName = "carrierName")
    private String carrierName;

    @DynamoDBAttribute(attributeName = "currentStatus")
    private String currentStatus;

    @DynamoDBAttribute(attributeName = "creationDate")
    private String creationDate;

    @DynamoDBAttribute(attributeName = "moveType")
    private String moveType;

    @DynamoDBAttribute(attributeName = "ocbnNumber")
    private String ocbnNumber;

    @DynamoDBAttribute(attributeName = "source")
    private String source;

    @DynamoDBAttribute(attributeName = "versionDate")
    private String versionDate;

    @JsonIgnore
    @DynamoDBHashKey(attributeName = "hashKey")
    @Override
    public String getHashKey() {
        return Stream.of(inttraCompanyId, billOfLading, bookingId)
                .map(s -> s == null ? "" : s)
                .collect(joining(KEY_SPLITTER));
    }

    @Override
    public void setHashKey(String hashKey) {
        final String[] keys = hashKey.split("\\" + KEY_SPLITTER);
        this.setInttraCompanyId(keys[0]);
        this.setBillOfLading(keys[1]);
        this.setBookingId(keys[2]);
    }

    @JsonIgnore
    @DynamoDBAttribute(attributeName = "inttraCompanyIdBillOfLading")
    @DynamoDBIndexHashKey(globalSecondaryIndexName = INTTRA_COMPANY_ID_BL_INDEX_NAME)
    public String getInttraCompanyIdBillOfLadingKey() {
        return Stream.of(inttraCompanyId, billOfLading)
                .map(s -> s == null ? "" : s)
                .collect(joining(KEY_SPLITTER));
    }

    public void setInttraCompanyIdBillOfLadingKey(String inttraCompanyIdBillOfLadingKey) {
        final String[] keys = inttraCompanyIdBillOfLadingKey.split("\\" + KEY_SPLITTER);
        this.setInttraCompanyId(keys[0]);
        this.setBillOfLading(keys[1]);
    }

    public String getInttraCompanyId() {
        return inttraCompanyId;
    }

    public void setInttraCompanyId(String inttraCompanyId) {
        this.inttraCompanyId = inttraCompanyId;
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

    public BookingLocationModel getPlaceOfReceipt() {
        return placeOfReceipt;
    }

    public void setPlaceOfReceipt(BookingLocationModel placeOfReceipt) {
        this.placeOfReceipt = placeOfReceipt;
    }

    public BookingLocationModel getPlaceOfDelivery() {
        return placeOfDelivery;
    }

    public void setPlaceOfDelivery(BookingLocationModel placeOfDelivery) {
        this.placeOfDelivery = placeOfDelivery;
    }

    public List<BookingCargoModel> getCargos() {
        return cargos;
    }

    public void setCargos(List<BookingCargoModel> cargos) {
        this.cargos = cargos;
    }

    public List<BookingContainerModel> getContainers() {
        return containers;
    }

    public void setContainers(List<BookingContainerModel> containers) {
        this.containers = containers;
    }

    public List<BookingLegModel> getLegs() {
        return legs;
    }

    public void setLegs(List<BookingLegModel> legs) {
        this.legs = legs;
    }

    public String getCarrierName() {
        return carrierName;
    }

    public void setCarrierName(String carrierName) {
        this.carrierName = carrierName;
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

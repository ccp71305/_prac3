package com.inttra.mercury.shipment.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import static com.inttra.mercury.dynamo.respository.id.DynamoDBId.KEY_SPLITTER;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.shipment.rto.Booking;
import com.inttra.mercury.shipment.rto.Si;
import java.util.List;
import static java.util.stream.Collectors.joining;
import java.util.stream.Stream;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import org.hibernate.validator.constraints.NotEmpty;

@DynamoDBTable(tableName = "booking")
public class DynamoDBShipmentBooking implements DynamoHashKey<String> {

    @NotNull
    @DynamoDBAttribute
    private String billOfLading; // part of hashKey

    @NotNull
    @DynamoDBAttribute
    private String scac; // part of hashKey

//    @NotNull
//    @DynamoDBTypeConvertedEnum
//    @DynamoDBAttribute
//    private ModuleType moduleType; // part of hashKey
    @Valid
    @NotEmpty
    @DynamoDBAttribute(attributeName = "booking")
    private List<Booking> booking;

    @Valid
    @NotEmpty
    @DynamoDBAttribute(attributeName = "si")
    private List<Si> si;

    @JsonIgnore
    @DynamoDBHashKey(attributeName = "hashKey")
    @Override
    public String getHashKey() {
        return Stream.of(billOfLading, scac)
                .map(s -> s == null ? "" : s)
                .collect(joining(KEY_SPLITTER));
    }

    @Override
    public void setHashKey(String hashKey) {
        final String[] keys = hashKey.split("\\" + KEY_SPLITTER);
        this.setBillOfLading(keys[0]);
        this.setScac(keys[1]);
    }

    public String getBillOfLading() {
        return billOfLading;
    }

    public void setBillOfLading(String billOfLading) {
        this.billOfLading = billOfLading;
    }

    public String getScac() {
        return scac;
    }

    public void setScac(String scac) {
        this.scac = scac;
    }

    public List<Booking> getBooking() {
        return booking;
    }

    public void setBooking(List<Booking> booking) {
        this.booking = booking;
    }

    public List<Si> getSi() {
        return si;
    }

    public void setSi(List<Si> si) {
        this.si = si;
    }

}

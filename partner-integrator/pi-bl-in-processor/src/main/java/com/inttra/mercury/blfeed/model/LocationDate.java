package com.inttra.mercury.blfeed.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.blfeed.model.types.DateFormat;
import com.inttra.mercury.blfeed.model.types.LocationDateType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@DynamoDBDocument
@AllArgsConstructor
public class LocationDate extends Date {

    private LocationDateType type;

    public LocationDate(LocationDateType type, String dateValue, DateFormat dateFormat) {
        super(dateValue, dateFormat);
        this.type = type;
    }

    public LocationDate(LocationDateType type, LocalDateTime localDateTime) {
        super(localDateTime);
        this.type = type;
    }
}

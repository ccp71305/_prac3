package com.inttra.mercury.webbl.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import com.inttra.mercury.webbl.model.types.DateFormat;
import com.inttra.mercury.webbl.model.types.LocationDateType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@DynamoDbBean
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

package com.inttra.mercury.blfeed.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.blfeed.model.types.DateFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
@Slf4j
public class Date {
    private String dateValue;

    @DynamoDBTypeConvertedEnum
    private DateFormat dateFormat;

    public Date(LocalDateTime localDateTime) {
        dateValue = DateFormat.CCYYMMDDHHMMSS.toString(localDateTime);
        dateFormat = DateFormat.CCYYMMDDHHMMSS;
    }
}

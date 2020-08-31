package com.inttra.mercury.visibility.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;


@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
@Slf4j
@ApiModel
public class Date implements Comparable<Date> {
    private String dateValue;

    @DynamoDBTypeConvertedEnum
    private DateFormat dateFormat;

    @Override
    public int compareTo(Date other) {
        return Comparator.nullsFirst(String::compareTo).compare(dateValue, other.dateValue);
    }
}


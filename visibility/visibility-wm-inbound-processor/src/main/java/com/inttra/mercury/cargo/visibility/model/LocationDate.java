package com.inttra.mercury.cargo.visibility.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Slf4j
@DynamoDBDocument
public class LocationDate {

    @DynamoDBTypeConvertedEnum
    private LocationDateType type;

    private String dateValue;

    @DynamoDBTypeConvertedEnum
    private DateFormat dateFormat;

    @DynamoDBIgnore
    @JsonIgnore
    public LocalDateTime getLocalDateTime() {
        log.debug("DateFormat  used = {}, dateValue passed ={}", this.dateFormat != null ? this.dateFormat.name() : null, this.dateValue);
        LocalDateTime dateTime;
        try {
            dateTime = this.dateFormat != null && this.dateValue != null ? this.dateFormat.toLocalDateTime(this.dateValue) : null;
        } catch (DateTimeParseException dpe) {
            dateTime = null;
            log.error("DateTimeParseException caught, invalid date value. ParsedString = {}, Error Index = {}, Message ={}", new Object[]{dpe.getParsedString(), dpe.getErrorIndex(), dpe.getMessage()});
        }

        return dateTime;
    }
}

package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.shippinginstruction.model.Common.Types.DateFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
@Slf4j
public class Date {
    public static final String ERROR_999990 = "999990";

    @Size(max = 35, message = ERROR_999990)
    private String dateValue;

    @DynamoDBTypeConvertedEnum
    private DateFormat dateFormat;

    public Date(LocalDateTime localDateTime) {
        dateValue = DateFormat.CCYYMMDDHHMMSS.toString(localDateTime);
        dateFormat = DateFormat.CCYYMMDDHHMMSS;
    }

    @JsonIgnore
    @DynamoDBIgnore
    public LocalDateTime getLocalDateTime() {
        return dateFormat != null && dateValue != null ? dateFormat.toLocalDateTime(dateValue) : null;
    }


    public String formatDate(String newDateFormat) {
        try {
            return this.getLocalDateTime().format(DateTimeFormatter.ofPattern(newDateFormat));
        } catch (DateTimeParseException e) {
            return this.getDateValue();
        }
    }

    @JsonIgnore
    @DynamoDBIgnore
    public String getFormattedDate() {
        // TODO : Validator should happens before this. Format exception handle can be removed after.
        try {
            LocalDateTime localDateTime = getLocalDateTime();
            if (localDateTime != null) {
                return localDateTime.format(DateTimeFormatter.ofPattern("uuuu-MM-dd"));
            }
        } catch (DateTimeParseException e) {
            log.error("Not able to parse date time", e);
        }
        return null;
    }

    @JsonIgnore
    @DynamoDBIgnore
    public String getFormattedDateWithTime() {
        // TODO : Validator should happens before this. Format exception handle can be removed after.
        try {
            LocalDateTime localDateTime = getLocalDateTime();
            if (localDateTime != null) {
                return localDateTime.format(DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm"));
            }
        } catch (DateTimeParseException e) {
            log.error("Not able to parse date time", e);
        }
        return null;
    }
}

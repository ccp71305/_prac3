package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class Date {
    public static final String ERROR_999990 = "999990";

    @Size(max = 35, message = ERROR_999990)
    private String dateValue;

    private DateFormat dateFormat;
    
    public Date(LocalDateTime localDateTime) {
    	dateValue = DateFormat.CCYYMMDDHHMMSS.toString(localDateTime);
    	dateFormat = DateFormat.CCYYMMDDHHMMSS;
    }
    
    public LocalDateTime toLocalDateTime() {
    	return dateFormat != null && dateValue != null ? dateFormat.toLocalDateTime(dateValue) : null;
    }

    public String formatDate(String newDateFormat) {
        return this.toLocalDateTime().format(DateTimeFormatter.ofPattern(newDateFormat));
    }

    @JsonIgnore
    public String getFormattedDate() {
        return this.toLocalDateTime().format(DateTimeFormatter.ofPattern("YYYY-MM-DD"));
    }
    
}

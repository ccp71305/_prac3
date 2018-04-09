package com.inttra.mercury.booking.model.Common.Artifacts;

import java.time.LocalDateTime;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class Date {

    private String dateValue;

    private DateFormat dateFormat;
    
    public Date(LocalDateTime localDateTime) {
    	dateValue = DateFormat.CCYYMMDDHHMMSS.toString(localDateTime);
    	dateFormat = DateFormat.CCYYMMDDHHMMSS;
    }
    
    public LocalDateTime toLocalDateTime() {
    	return dateFormat.toLocalDateTime(dateValue);
    }
    
}

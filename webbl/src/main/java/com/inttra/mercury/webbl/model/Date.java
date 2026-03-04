package com.inttra.mercury.webbl.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import com.inttra.mercury.webbl.model.types.DateFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
@Builder
@Slf4j
public class Date {
    private String dateValue;

    private DateFormat dateFormat;

    public Date(LocalDateTime localDateTime) {
        dateValue = DateFormat.CCYYMMDDHHMMSS.toString(localDateTime);
        dateFormat = DateFormat.CCYYMMDDHHMMSS;
    }
}

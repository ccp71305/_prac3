package com.inttra.mercury.booking.model.Common.Artifacts;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.HaulageDateType;
import java.time.LocalDateTime;
import java.util.Arrays;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.inbound.confirmation.types.BCHaulageDateType;
import com.inttra.mercury.booking.model.Common.Types.DateType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@DynamoDBDocument
public class HaulageDate extends Date {

    private String haulageDateType;

    public HaulageDate(LocalDateTime localDateTime, HaulageDateType haulageDateType) {
        super(localDateTime);
        this.haulageDateType = String.valueOf(haulageDateType);
    }

    public HaulageDate(String dateValue, DateFormat dateFormat, HaulageDateType haulageDateType) {
        super(dateValue, dateFormat);
        this.haulageDateType = String.valueOf(haulageDateType);
    }

    @JsonIgnore
    public HaulageDateType getDateType() {
        return Arrays.stream(HaulageDateType.values())
            .filter(value -> value.toString().equalsIgnoreCase(this.haulageDateType))
            .findFirst()
            .orElse(null);
    }
}

package com.inttra.mercury.cam.forecast.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import io.dropwizard.validation.ValidationMethod;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;

@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class WeeklyQuantity {
    private int yearAndWeek;

    @Min(1)
    private int quantity;

    @DynamoDBIgnore
    @JsonIgnore
    @ValidationMethod(message = "yearAndWeek is invalid. Required format is YYYYWW, e.g. 201735")
    public boolean isYearAndWeekValid() {
        return YearAndWeek.isValid(yearAndWeek);
    }
}

package com.inttra.mercury.rates.api.infrastructure.persistence.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.infrastructure.repository.LocalDateTimeTypeConverter;
import com.inttra.mercury.rates.commons.infrastructure.repository.LocalDateTypeConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class SearchHistoryQueryDynamoDB {
    private CanonicalLocation origin;
    private CanonicalLocation destination;
    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    private LocalDate effectiveFrom;
    @DynamoDBTypeConverted(converter = LocalDateTypeConverter.class)
    private LocalDate effectiveUntil;
    @DynamoDBTypeConverted(converter = LocalDateTimeTypeConverter.class)
    private LocalDateTime timeOfSearch;
    private Integer amountOfWeeksOut;
}

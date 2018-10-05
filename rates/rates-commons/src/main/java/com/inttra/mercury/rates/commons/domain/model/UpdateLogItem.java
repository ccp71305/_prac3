package com.inttra.mercury.rates.commons.domain.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.commons.infrastructure.repository.LocalDateTimeTypeConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Optional;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class UpdateLogItem {
    @DynamoDBTypeConverted(converter = LocalDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd['T']HH:mm:ss")
    private LocalDateTime dateTimeUtc;
    private String updateTrigger;
    private Integer byRateOwner;
    private String byFilename;

    public static UpdateLogItem from(QueueCommand.CanonicalRateSaveCommand command) {
        return UpdateLogItem.builder()
                .dateTimeUtc(command.getCreated())
                .byFilename(command.getByFilename())
                .byRateOwner(Optional.ofNullable(command.getContext())
                        .map(RateOwnerContext::getGlobalRateOwnerId)
                        .orElse(null))
                .updateTrigger(command.getCommandTrigger().name())
                .build();
    }

    public static UpdateLogItem from(QueueCommand.CanonicalAddonSaveCommand command) {
        return UpdateLogItem.builder()
                .dateTimeUtc(command.getCreated())
                .byFilename(command.getByFilename())
                .updateTrigger(command.getCommandTrigger().name())
                .build();
    }
}

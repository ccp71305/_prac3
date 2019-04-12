package com.inttra.mercury.rates.commons.domain.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.inttra.mercury.rates.commons.application.persistence.QueueCommand;
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext;
import com.inttra.mercury.rates.commons.infrastructure.repository.LocalDateTimeTypeConverter;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
@ApiModel(description = "Designates single change to rate")
public class UpdateLogItem {
    @DynamoDBTypeConverted(converter = LocalDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd['T']HH:mm:ss")
    @ApiModelProperty(value = "When the change happened in UTC", example = "2019-03-14[T]15:15:45")
    private LocalDateTime dateTimeUtc;

    @ApiModelProperty(value = "Change triggered by Rest API or file processing", allowableValues = "API_REQUEST, FILE")
    private String updateTrigger;

    @ApiModelProperty(value = "Inttra-specific rate owner id that triggers the update (if available)")
    private Integer byRateOwner;

    @ApiModelProperty(value = "Points to source file name if rate was obtained from file")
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

package com.inttra.mercury.cam.forecast.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.cam.core.model.ContainerType;
import io.dropwizard.validation.ValidationMethod;
import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@DynamoDBDocument
public class ForecastDetails {
    /**
     * Customer participant id chosen from connections. Required
     */
    @Min(1)
    private int customerParticipantId;

    @Valid
    @NotNull
    private Seaport portOfLoad;

    @Valid
    @NotNull
    private Seaport porOfDischarge;

    /**
     * Container Type unique code. Required
     */
    @NotBlank
    private String containerType;
    private String comments;

    @DynamoDBAttribute(attributeName = "allocationPreferences")
    private List<AllocationPreference> allocationPreferences;

    @DynamoDBIgnore
    @JsonIgnore
    @ValidationMethod(message = "Invalid container type")
    public boolean isContainerTypeValid() {
        return ContainerType.of(containerType).isPresent();
    }
}

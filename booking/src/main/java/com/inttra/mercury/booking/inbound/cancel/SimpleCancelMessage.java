package com.inttra.mercury.booking.inbound.cancel;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import java.util.List;

@DynamoDBDocument
@Data
@NoArgsConstructor
public class SimpleCancelMessage {

    @JsonProperty
    @Valid
    Date messageDate;


    @JsonProperty
    @Valid
    String inttraReferenceNumber;

    @JsonProperty
    @Valid
    List<String> comments;
}

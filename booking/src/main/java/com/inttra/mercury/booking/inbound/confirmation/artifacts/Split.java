package com.inttra.mercury.booking.inbound.confirmation.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.inbound.confirmation.types.SplitReason;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;
import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class Split {

    public static final String ERROR_999990 = "999990";

    @Size(max = 1024, message = ERROR_999990)
    @JsonProperty
    private String comments;

    private List<SplitReason> splitReason;

    @Size(max = 1024, message = ERROR_999990)
    @JsonProperty
    private String description;
}

package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Types.TemperatureType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@Builder
public class Temperature {
    @JsonIgnore
    private static final String ERROR_666660 = "666660";

    @JsonIgnore
    public static final String ERROR_999990 = "999990";

    @NotNull(message = ERROR_666660)
    private TemperatureType type;

    @Size(max = 5, message = ERROR_999990)
    private String value;
}

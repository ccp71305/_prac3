package com.inttra.mercury.shippinginstruction.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Location;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class Transport {
    @Valid
    @JsonProperty
    private Carriage carriage;

    @Valid
    @JsonProperty
    private List<Location>locations = new ArrayList<Location>();

}

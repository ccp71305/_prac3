package com.inttra.mercury.shippinginstruction.model.Common;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Country;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.LocationType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@DynamoDBDocument
@JsonPropertyOrder({
        "locationIdentifier",
        "locationName",
        "countryName"})
public class Location {

    @ApiModelProperty(value = "UNLOC / PartnerAlias")
    private LocationIdentifierType identifierType;

    @Size(max = 25)
    private String identifierValue;

    @Size(max = 100)
    private String locationName;

    @Size(max = 25)
    private String countryName;
}

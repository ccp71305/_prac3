package com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Country;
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
        "locationType",
        "identifierType",
        "identifierValue",
        "city",
        "subdivision",
        "country",
        "locationSystemLiteral",
        "locationDate",})
public class Location {

    public static final String ERROR_999990 = "999990";

    @ApiModelProperty
    private LocationType locationType;

    @ApiModelProperty(value = "UNLOC / PartnerAlias")
    private LocationIdentifierType identifierType;

    @Size(max = 25, message = ERROR_999990)
    @ApiModelProperty(value = "Must be valid UNLOC or Alias of the submitter stored in INTTRA.")
    private String identifierValue;

    @Size(max = 256, message = ERROR_999990)
    private String city;

    @Size(max = 70, message = ERROR_999990)
    private String subdivision;

    @Valid
    private Country country;

    @ApiModelProperty(value = "Not used.")
    private String locationSystemLiteral;

    @ApiModelProperty(value = "Internal only.")
    private String locationResolvedAlias;

    private List<LocationDate> locationDates;

    @JsonIgnore
    public LocationDate getLocationDate() {
        return !(locationDates == null || locationDates.isEmpty()) ? locationDates.get(0) : null;
    }

    /**
     * Used by email
     */
    @JsonIgnore
    @DynamoDBIgnore
    public String getFormattedLocation() {
        String countryString = null;
        if (country != null) {
            if (country.getCountryCodeValue() != null) {
                countryString = country.getCountryCodeValue();
            } else {
                countryString = country.getCountryName();
            }
        }
        String location = Stream.of(city, subdivision, countryString)
                .filter(Objects::nonNull)
                .collect(joining(","));

        String unloc = (identifierValue != null && identifierType == LocationIdentifierType.UNLOC)
                ? (" (" + identifierValue + ")") : "";

        return location + unloc;

    }
}

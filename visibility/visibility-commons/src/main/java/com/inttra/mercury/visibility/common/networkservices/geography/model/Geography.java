package com.inttra.mercury.visibility.common.networkservices.geography.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Comparator;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBDocument
public class Geography implements Comparable<Geography> {
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Integer locationId;

    private String locationName;

    private String countryName;

    private String unLocode;

    private String countryCode;

    private String subdivisionName;

    private String locationAlias;

    @Override
    public int compareTo(Geography other) {
        return Comparator.nullsFirst(String::compareTo).compare(locationName, locationName);
    }
}

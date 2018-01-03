package com.inttra.mercury.cam.customer.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.Size;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder(alphabetic = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBDocument
public class Address {
    @NotBlank
    @Size(max = 40)
    private String street1;

    @Size(max = 40)
    private String street2;

    @NotBlank
    @Size(max = 256)
    private String city;

    @NotBlank
    @Size(max = 70)
    private String subdivision;

    @NotBlank
    @Size(max = 70)
    private String country;

    @Size(max = 17)
    private String postalCode;

    private Integer geoLocationId;
}

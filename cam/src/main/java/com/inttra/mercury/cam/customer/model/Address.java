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
    public static final int STREET1_MAX = 50;
    public static final int STREET2_MAX = 50;
    public static final int CITY_MAX = 256;
    public static final int STATE_MAX = 70;
    public static final int COUNTRY_MAX = 70;
    public static final int POSTAL_CODE_MAX = 17;

    @NotBlank
    @Size(max = STREET1_MAX)
    private String street1;

    @Size(max = STREET2_MAX)
    private String street2;

    @NotBlank
    @Size(max = CITY_MAX)
    private String city;

    @Size(max = STATE_MAX)
    private String subdivision;

    @NotBlank
    @Size(max = COUNTRY_MAX)
    private String country;

    @Size(max = POSTAL_CODE_MAX)
    private String postalCode;

    private Integer geoLocationId;
}

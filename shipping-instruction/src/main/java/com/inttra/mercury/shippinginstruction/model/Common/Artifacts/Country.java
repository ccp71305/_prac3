package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.shippinginstruction.model.Common.Types.CountryCodeType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class Country {

    public static final String ERROR_999990 = "999990";

    @DynamoDBTypeConvertedEnum
    @ApiModelProperty(value = "ISO type")
    private CountryCodeType countryCodeType;

    @ApiModelProperty(value = "Must be valid ISO country code")
    private String countryCodeValue;

    @Size(max = 70, message = ERROR_999990)
    private String countryName;
}

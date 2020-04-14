package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.shippinginstruction.model.Common.Types.CountryCodeType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIFilerType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class SIManifestFilingDetail {
    @DynamoDBTypeConvertedEnum
    private SIFilerType filer;

    private String filerId;

    @DynamoDBTypeConvertedEnum
    @ApiModelProperty(value = "ISO type")
    private CountryCodeType filingCountryCodeType;

    private String filingCountryCode;
}

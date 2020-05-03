package com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.CurrencyCodeType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@DynamoDBDocument
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Amount {
    @ApiModelProperty(value = "Monetary value in provided currency code")
    private BigDecimal value;

    @DynamoDBTypeConvertedEnum
    @ApiModelProperty(value = "ISO type")
    private CurrencyCodeType currencyCodeType;

    @ApiModelProperty(value = "Must be valid ISO currency code")
    private String currencyCode;
}

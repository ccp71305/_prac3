package com.inttra.mercury.rates.commons.domain.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@ApiModel(value = "Customer", description = "NAC customer for NAC commodity rates")
public class Customer {
    @ApiModelProperty(value = "Customer name")
    private String name;
    @ApiModelProperty(value = "Optional Inttra internal id")
    private Integer inttraCompanyId;
    @ApiModelProperty(value = "Optional rate supplier-specific alias for the customer")
    private String alias;
}

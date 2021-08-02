package com.inttra.mercury.shippinginstruction.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
@Builder
public class PackageType {
    private int packageTypeId;
    private String description;
    private String ansiCode;
    private String edifactCode;
}

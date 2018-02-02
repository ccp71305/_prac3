package com.inttra.mercury.cam.contract.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.core.model.RateType;
import io.dropwizard.validation.ValidationMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBDocument
public class Commitment {
    @NotNull
    @DynamoDBTypeConvertedEnum
    private RateType rateType;

    @Min(1)
    private int mqcsInTEUs;

    @JsonIgnore
    @Deprecated
    private Integer accountId;

    private String accountKey;

    private String accountName;

    @JsonIgnore
    @DynamoDBIgnore
    @ValidationMethod(message = "Account Key is required for rate type of NAC.")
    public boolean isAccountKeySetForNAC() {
        return RateType.NAC != rateType || StringUtils.isNotBlank(accountKey);
    }
}

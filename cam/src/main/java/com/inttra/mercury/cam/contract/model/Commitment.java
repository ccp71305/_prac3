package com.inttra.mercury.cam.contract.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.amazonaws.util.CollectionUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.validation.ContainerQuantity;
import io.dropwizard.validation.ValidationMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@DynamoDBDocument
public class Commitment {
    @NotNull
    @DynamoDBTypeConvertedEnum
    private RateType rateType;

    @DynamoDBAttribute
    @Min(ContainerQuantity.MIN)
    private Integer mqcsInTEUs;

    @Deprecated
    @JsonIgnore
    private String accountKey;

    @Deprecated
    @JsonIgnore
    private String accountName;

    @Valid
    @DynamoDBAttribute
    private List<Account> accounts;

    @JsonIgnore
    @DynamoDBIgnore
    @ValidationMethod(message = "Invalid contract term. NAC rate needs to be associated with Term Account Alias values.")
    public boolean isAccountListValidIfNAC() {
        if (rateType == RateType.NAC) {
            return !CollectionUtils.isNullOrEmpty(accounts) && accounts.stream().allMatch(Objects::nonNull);
        }
        return true;
    }

    @JsonIgnore
    @DynamoDBIgnore
    @ValidationMethod(message = "Invalid contract term. FAK rate cannot be associated with Term Account Alias values.")
    public boolean isAccountListValidIfFAK() {
        if (rateType == RateType.FAK) {
            return CollectionUtils.isNullOrEmpty(accounts);
        }
        return true;
    }
}

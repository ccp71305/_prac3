package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class GoodsReference {

    public static final String ERROR_999990 = "999990";

    @DynamoDBTypeConvertedEnum
    @ApiModelProperty(required = true, value = "Reference Type.")
    private GoodsReferenceType type;

    @ApiModelProperty(required = true, value = "The reference value of the selected type.")
    private String value;

    @DynamoDBTypeConvertedEnum
    @ApiModelProperty(value = "Must be preset if Issue Date or ExpiryDate is provided.")
    private DateFormat dateFormat;

    @Size(max = 35, message = ERROR_999990)
    @ApiModelProperty(value = "Must be present if Date Format is provided.")
    private String issueDate;

    @Size(max = 35, message = ERROR_999990)
    @ApiModelProperty(value = "Must be present if Date Format is provided.")
    private String expiryDate;

    /**
     * Used by email template
     */
    @DynamoDBIgnore
    @JsonIgnore
    public LocalDateTime getIssueDateLocalDateTime() {
        return dateFormat != null && issueDate != null ? dateFormat.toLocalDateTime(issueDate) : null;
    }

    /**
     * Used by email template
     */
    @DynamoDBIgnore
    @JsonIgnore
    public LocalDateTime getExpiryDateLocalDateTime() {
        return dateFormat != null && expiryDate != null ? dateFormat.toLocalDateTime(expiryDate) : null;
    }
}

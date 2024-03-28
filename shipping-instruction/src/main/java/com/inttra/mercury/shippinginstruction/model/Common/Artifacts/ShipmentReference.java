package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.shippinginstruction.model.Common.Types.DateFormat;
import com.inttra.mercury.shippinginstruction.model.request.types.SIReferenceType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@DynamoDBDocument
@JsonPropertyOrder({"referenceType", "dateFormat", "issueDate", "expiryDate"})
@Builder
@AllArgsConstructor
public class ShipmentReference implements TransactionReference {
    public static final String ERROR_999990 = "999990";

    @DynamoDBTypeConvertedEnum
    private SIReferenceType referenceType;

    private String referenceValue;

    private DateFormat dateFormat;

    @Size(max = 35, message = ERROR_999990)
    @ApiModelProperty(value = "Valid for ExportLicenseNumber only")
    private String issueDate;

    @Size(max = 35, message = ERROR_999990)
    @ApiModelProperty(value = "Valid for ExportLicenseNumber only")
    private String expiryDate;

    public ShipmentReference(SIReferenceType referenceType, String referenceValue) {
        this.referenceType = referenceType;
        this.referenceValue = referenceValue;
    }

    public String calcReferenceType() {
        return referenceType != null ? referenceType.toString() : null;
    }

    @DynamoDBIgnore
    @JsonIgnore
    public LocalDateTime getIssueDateLocalDateTime() {
        return dateFormat != null && issueDate != null ? dateFormat.toLocalDateTime(issueDate) : null;
    }

    @DynamoDBIgnore
    @JsonIgnore
    public LocalDateTime getExpiryDateLocalDateTime() {
        return dateFormat != null && expiryDate != null ? dateFormat.toLocalDateTime(expiryDate) : null;
    }
}

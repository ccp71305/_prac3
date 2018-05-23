package com.inttra.mercury.booking.inbound.confirmation.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class BCReference implements TransactionReference {
    public static final String ERROR_999990 = "999990";

    private String referenceType;

    @Size(max = 35, message = ERROR_999990)
    private String referenceValue;

    private DateFormat dateFormat;

    @Size(max = 35, message = ERROR_999990)
    private String issueDate;

    @Size(max = 35, message = ERROR_999990)
    private String expiryDate;
    
    public BCReference(BCReferenceType referenceType, String referenceValue) {
    	this.referenceType = String.valueOf(referenceType);
    	this.referenceValue = referenceValue;
    }
    
    public String calcReferenceType() {
    	return getReferenceType();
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

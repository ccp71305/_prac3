package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class GoodsReference {
    public static final String ERROR_999990 = "999990";

    @DynamoDBTypeConvertedEnum 
    private GoodsReferenceType type;

    @DynamoDBTypeConvertedEnum 
    private DateFormat dateFormat;

    @Size(max = 35, message = ERROR_999990)
    private String value;

    @Size(max = 35, message = ERROR_999990)
    private String issueDate;

    @Size(max = 35, message = ERROR_999990)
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

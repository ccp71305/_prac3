package com.inttra.mercury.emailservice.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Date;
import javax.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBDocument
public class EmailDetails {

    @NotNull
    @NotEmpty
    private String messageID;

    @DynamoDBTypeConvertedEnum
    private EmailBounceType emailBounceType;

    private String emailPayload;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date emailDate;

    private String senderApp;
}

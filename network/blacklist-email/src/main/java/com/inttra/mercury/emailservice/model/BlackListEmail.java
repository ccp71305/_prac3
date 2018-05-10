package com.inttra.mercury.emailservice.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import javax.validation.Valid;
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
@DynamoDBTable(tableName = "blacklisted_email")
public class BlackListEmail implements DynamoHashKey<String> {

    @DynamoDBAttribute
    @NotNull
    @NotEmpty
    @Valid
    private String emailAddress;

    @DynamoDBAttribute
    @Valid
    private List<EmailDetails> emailDetailsList = new ArrayList<>();

    @DynamoDBAttribute
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date created;

    @DynamoDBAttribute
    private boolean enabled;

    @JsonIgnore
    @DynamoDBHashKey(attributeName = "hashKey")
    @Override
    public String getHashKey() {
        return this.emailAddress;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.emailAddress = hashKey;
    }


    public void addToEmailDetailList(List<EmailDetails> paramEmailDetails) {
        if(this.emailDetailsList == null) {
            emailDetailsList = new ArrayList<>();
        }
        if (paramEmailDetails != null) {
            Map<String,EmailDetails> emailDetailsMap = this.emailDetailsList.stream().filter(Objects::nonNull)
                .collect(Collectors.toMap(EmailDetails::getMessageID,emailDetails -> emailDetails));

            paramEmailDetails.stream().filter(Objects::nonNull).filter(emailDetails -> !Strings.isNullOrEmpty(emailDetails.getMessageID()))
                .forEach(emailDetails -> {
                    emailDetailsMap.put(emailDetails.getMessageID(),emailDetails);
                });
            this.emailDetailsList = emailDetailsMap.values().stream().collect(Collectors.toList());
        }
  }


}

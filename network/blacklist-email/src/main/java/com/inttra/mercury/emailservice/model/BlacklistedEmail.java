package com.inttra.mercury.emailservice.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBTable(tableName = "blacklisted_email")
public class BlacklistedEmail implements DynamoHashKey<String> {

    @DynamoDBAttribute
    private String emailAddress;

    @DynamoDBAttribute
    private List<EmailDetails> emailDetailsList = new ArrayList<>();

    @DynamoDBAttribute
    private LocalDateTime created;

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


    public void addToEmailDetailList(List<EmailDetails> emailDetails) {
        if(this.emailDetailsList == null) {
            emailDetailsList = new ArrayList<>();
        }
        if (emailDetails != null) {
            this.emailDetailsList.addAll(emailDetails);
        }
  }
}

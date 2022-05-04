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
import javax.validation.constraints.NotBlank;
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
public class BlacklistEmail implements Expires, DynamoHashKey<String> {

    private static final String TYPE_MANUAL = "Manual";
    private static final String NOT_APPLICABLE = "N/A";

    @DynamoDBAttribute
    @NotNull
    @NotEmpty
    @NotBlank
    @Valid
    private String emailAddress;

    @DynamoDBAttribute
    @Valid
    private List<String> emailMessageStorageLink = new ArrayList<>();

    @DynamoDBAttribute
    @Valid
    private String type;

    @DynamoDBAttribute
    @Valid
    private String subType;

    @DynamoDBAttribute
    @Valid
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdOn;

    @DynamoDBAttribute
    @Valid
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date expiresOn;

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

    public String getSubType(){if(TYPE_MANUAL.equalsIgnoreCase(this.type)){ return NOT_APPLICABLE;}return this.subType;}

    @DynamoDBAttribute
    @Valid
    private String createdBy;

    @DynamoDBAttribute
    @Valid
    private String lastModifiedBy;

    @DynamoDBAttribute
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Valid
    private Date lastModifiedOn;
}

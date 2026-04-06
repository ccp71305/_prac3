package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.util.StringListPattern;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@JsonIgnoreProperties(ignoreUnknown = true)
public class Contact {
    @JsonIgnore
    public static final String ERROR_999990 = "999990";
    @JsonIgnore
    private static final String ERROR_666660 = "666660";

    @JsonProperty
    @NotNull(message = ERROR_666660)
    @Size(max = 35, message = ERROR_999990)
    private String name;

    @JsonProperty
    @NotNull(message = ERROR_666660)
    @ApiModelProperty(value = "Note: Information Contact and Notification Contact type is used for Transaction Party Contact.")
    @DynamoDBTypeConvertedEnum
    private ContactType contactType;

    @JsonProperty
    @StringListPattern(max = 512 , message = ERROR_999990)
    private List<String> phones = new ArrayList<>();

    @JsonProperty
    @StringListPattern(max = 512 , message = ERROR_999990)
    private List<String> faxes = new ArrayList<>();

    @JsonProperty
    @StringListPattern(max = 512 , message = ERROR_999990)
    private List<String> emails = new ArrayList<>();

    @DynamoDBIgnore
    @JsonIgnore
    public void addPhone(String phone) {
        if (this.phones == null) {
            this.phones = new ArrayList<>();
        }
        phones.add(phone);
    }

    @DynamoDBIgnore
    @JsonIgnore
    public void addFax(String fax) {
        if (this.faxes == null) {
            this.faxes = new ArrayList<>();
        }
        faxes.add(fax);
    }

    @DynamoDBIgnore
    @JsonIgnore
    public void addEmail(String email) {
        if (emails == null) {
            this.emails = new ArrayList<>();
        }
        emails.add(email);
    }
}

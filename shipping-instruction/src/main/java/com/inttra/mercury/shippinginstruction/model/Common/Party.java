package com.inttra.mercury.shippinginstruction.model.Common;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.Strings;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Address;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Contact;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.shippinginstruction.model.Common.Types.ContactType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Document;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.shippinginstruction.util.EnumValidator;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Data
@DynamoDBDocument
public class Party {
    public static final String ERROR_999990 = "999990";
    public static final String ERROR_555555 = "555555";

    @JsonProperty
    @EnumValidator(enumType = PartyRole.class, message = ERROR_555555)
    @ApiModelProperty(required = true, value = "Party Role.") //TODO: whu not enum?
    private PartyRole role;

    @Size(max = 70, message = ERROR_999990)
    private String name;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    @ApiModelProperty(value = "Must be INTTRA Partner ID if provided. Booker and Carrier - must include partyINTTRACompanyId or partyAlias.")
    private String inttraCompanyId;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    @ApiModelProperty(value = "Must be Alias defined in INTTRA Network if provided. Booker and Carrier - must include partyINTTRACompanyId or partyAlias.")
    private String alias;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    @DynamoDBIgnore
    private String nameAddress1;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    @DynamoDBIgnore
    private String nameAddress2;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    @DynamoDBIgnore
    private String nameAddress3;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    @DynamoDBIgnore
    private String nameAddress4;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    @DynamoDBIgnore
    private String nameAddress5;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    @DynamoDBIgnore
    private String nameAddress6;


    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    private String street1;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    private String street2;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    private String city;

    @Size(max = 9, message = ERROR_999990)
    @JsonProperty
    private String state;

    @Size(max = 17, message = ERROR_999990)
    @JsonProperty
    private String postalCode;

    @Size(max = 2, message = ERROR_999990)
    @JsonProperty
    private String isoCountryCode;

    @Size(max = 35, message = ERROR_999990)
    @Valid
    @JsonProperty
    private String taxID;

    @Valid
    private List<Charge> charges;

    @Valid
    @JsonProperty
    @ApiModelProperty(value = "The contact at the specified party.")
    private List<Contact> contacts = new ArrayList<Contact>();

}

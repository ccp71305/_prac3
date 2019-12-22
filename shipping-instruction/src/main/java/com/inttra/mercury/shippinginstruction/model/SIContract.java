package com.inttra.mercury.shippinginstruction.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Date;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIReference;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;


@DynamoDBDocument
@Data
@NoArgsConstructor
@ApiModel(description = "The payload model for REQUEST and AMEND Shipping Instruction.")
public class SIContract {
    @Valid
    @ApiModelProperty
    private SIState siState;

    @JsonProperty
    @DynamoDBTypeConvertedEnum
    @ApiModelProperty(readOnly = true, value = "Submitted channel")
    private Channel channel;

    @JsonProperty
    @Valid
    @ApiModelProperty(value = "Date of the API message (CCYYMMDD and CCYYMMDDHHMM only formats acceptable)")
    private Date messageDate;

    @JsonProperty
    @Valid
    @ApiModelProperty(value = "Date of transaction described in the payload (CCYYMMDD and CCYYMMDDHHMM only formats acceptable)")
    private Date creationDate;

    @JsonProperty
    @ApiModelProperty(readOnly = true, value = "to identify a shippinginstruction lifecycle (Ex. The reference will be auto generated when request new shippinginstruction and used for Amend later)")
    private String inttraReference;

    @JsonProperty
    @ApiModelProperty
    private String versionId;

    @JsonProperty
    @DynamoDBTypeConvertedEnum
    @Valid
    @ApiModelProperty(required = true)
    private MoveType moveType;

    @JsonProperty
    @DynamoDBTypeConvertedEnum
    @Valid
    @ApiModelProperty(value = "Indicates full container load or less than container load")
    private ServiceType serviceType;

    @Valid
    @JsonProperty
    private List<SIReference> references = new ArrayList<>();

    @Valid
    @JsonProperty
    private List<TransactionParty> parties = new ArrayList<TransactionParty>();

    @Valid
    @JsonProperty
    private Carriage transportCarriage;

    @Valid
    @JsonProperty
    private List<Location> transactionLocations = new ArrayList<Location>();

}

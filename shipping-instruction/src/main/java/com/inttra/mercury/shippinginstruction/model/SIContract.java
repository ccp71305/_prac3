package com.inttra.mercury.shippinginstruction.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Charge;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Date;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Amount;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.BillOfLadingClause;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIComment;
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
    @DynamoDBTypeConvertedEnum
    @ApiModelProperty
    private SIState siState;

    @JsonProperty
    @DynamoDBTypeConvertedEnum
    @ApiModelProperty(readOnly = true, value = "Submitted channel")
    private Channel channel;

    @JsonProperty
    @Valid
    @ApiModelProperty(value = "Date/time the message was received")
    private Date messageDate;

    @JsonProperty
    @Valid
    @ApiModelProperty(value = "Date/time transaction was created")
    private Date creationDate;

    @JsonProperty
    @ApiModelProperty(readOnly = true, value = "Unique identifier for the first (Original) shippinginstruction - auto generated")
    private String inttraReference;

    @JsonProperty
    @ApiModelProperty(readOnly = true, value = "Unique identifier for the current version of this shippinginstruction - auto generated - will be the same as inttraReference for an Original SI")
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
    private Transport transportCarriage;

    @Valid
    @JsonProperty
    private List<Location> transactionLocations = new ArrayList<Location>();

    @Valid
    @JsonProperty
    private List<SIComment> SIComments = new ArrayList<>();

    @Valid
    @JsonProperty
    private ControlTotal controlTotal;

    @Valid
    @JsonProperty
    List<Charge> charges = new ArrayList<>();

    @Valid
    @JsonProperty
    List<Amount> amounts = new ArrayList<>();

    @Valid
    @JsonProperty
    List<BillOfLadingClause> billOfLadingClauses = new ArrayList<>();
}

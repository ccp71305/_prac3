package com.inttra.mercury.shippinginstruction.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Charge;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Date;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Amount;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIAdditionalDetails;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIBillOfLadingClause;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SICargo;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIControlTotal;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIEquipment;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIManifestFilingDetail;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIReference;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SITransport;
import com.inttra.mercury.shippinginstruction.model.request.types.Channel;
import com.inttra.mercury.shippinginstruction.model.request.types.DataSource;
import com.inttra.mercury.shippinginstruction.model.request.types.SIStateType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import java.util.List;


@DynamoDBDocument
@Data
@NoArgsConstructor
@ApiModel(description = "The payload model for REQUEST and AMEND Shipping Instruction.")
public class SIContract {
    @DynamoDBTypeConvertedEnum
    @ApiModelProperty
    private SIType siType;

    @ApiModelProperty("Unique identifier for the first (Original) Shipping Instruction - auto generated")
    private String inttraReference;

    @ApiModelProperty(value = "Unique identifier for the current version of this Shipping Instruction - auto generated - will be the same as inttraReference for an Original SI")
    private String versionId;

    @ApiModelProperty(value = "Consecutive sequence number, starting with 1. Increments by 1 for each version of a Shipping Instruction")
    private Integer sequence;

    @DynamoDBTypeConvertedEnum
    @ApiModelProperty(value = "Shipping Instruction state")
    private SIStateType siStateType;

    @ApiModelProperty(value = "Date/time when this version of Shipping Instruction was created")
    private Date messageDatetime;

    @ApiModelProperty(value = "Date/time when the original Shipping Instruction was created")
    private Date creationDatetime;

    @ApiModelProperty(value = "General comments")
    private List<String> comments;

    @Valid
    private SIControlTotal controlTotal;

    @DynamoDBTypeConvertedEnum
    private MoveType moveType;

    @DynamoDBTypeConvertedEnum
    @ApiModelProperty(value = "Indicates full container load or less than container load")
    private ServiceType serviceType;

    @Valid
    private List<Location> transactionLocations;

    @Valid
    private List<Charge> charges;

    @Valid
    private Amount shipmentDeclaredValue;

    @Valid
    private List<SIManifestFilingDetail> manifestFilingDetails;

    @Valid
    private List<SIBillOfLadingClause> billOfLadingClauses;

    @Valid
    private List<SIReference> references;

    @Valid
    private List<TransactionParty> parties;

    @Valid
    private SITransport transport;

    @Valid
    private List<SICargo> cargo;

    @Valid
    private List<SIEquipment> equipment;

    @DynamoDBTypeConvertedEnum
    @ApiModelProperty(value = "Submitted channel")
    private Channel channel;

    @DynamoDBTypeConvertedEnum
    @ApiModelProperty(value = "Processing source system generating shipping instructions transactions")
    private DataSource dataSource;

    @ApiModelProperty(value = "Customer identifier of shipping instructions transactions")
    private String shipmentId;

    private Date issueDatetime;

    @ApiModelProperty(value = "Additional details about shipping instructions transaction")
    private SIAdditionalDetails additionalDetails;
}

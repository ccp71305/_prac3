package com.inttra.mercury.shippinginstruction.model.Common;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Date;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIAdditionalDetails;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SICargo;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIEquipment;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SITransport;
import com.inttra.mercury.shippinginstruction.model.request.types.Channel;
import com.inttra.mercury.shippinginstruction.model.request.types.DataSource;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import java.util.List;


@DynamoDBDocument
@Data
@NoArgsConstructor
@ApiModel(description = "The payload model for REQUEST and AMEND Shipping Instruction.")
public class SIDraftDetail {

    public static final String INTTRA_REFERENCE_NUMBER_INDEX = "INTTRA_REFERENCE_NUMBER_INDEX";

    @Valid
    private List<Party> parties;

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

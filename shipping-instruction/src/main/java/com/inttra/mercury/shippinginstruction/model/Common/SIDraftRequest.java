package com.inttra.mercury.shippinginstruction.model.Common;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Charge;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Date;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Reference;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransportDetail;
import com.inttra.mercury.shippinginstruction.model.Common.Party;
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

import javax.validation.Valid;
import java.util.List;


@DynamoDBDocument
@Data
@NoArgsConstructor
@ApiModel(description = "The payload model for REQUEST and AMEND Shipping Instruction.")
public class SIDraftRequest {

    @Valid
    private List<Party> parties;

    @Valid
    private List<Reference> references;

    @Valid
    private List<TransportDetail> transportDetail;

    @Valid
    private List<Cargo> cargo;

    @Valid
    private List<Equipments> equipments;
}

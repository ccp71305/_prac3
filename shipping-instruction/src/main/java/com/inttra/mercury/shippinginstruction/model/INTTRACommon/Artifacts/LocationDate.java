package com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Date;
import com.inttra.mercury.shippinginstruction.model.Common.Types.DateFormat;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.LocationDateType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@DynamoDBDocument
@AllArgsConstructor
public class LocationDate extends Date {

    @ApiModelProperty(value =
            "BLReleaseDate - Not valid for Request/Amend\n" +
                    "EstimatedArrivalDate - Not valid for Request/Amend\n" +
                    "AMSFilingDueDate - Not valid for Request/Amend\n" +
                    "EstimatedDepartureDate - Not valid for Request/Amend\n" +
                    "ClosingDate - Not valid for Request/Amend\n" +
                    "EarliestDepartureDate\n" +
                    "LatestDeliveryDate"
    )
    private LocationDateType type;

    public LocationDate(LocationDateType type, String dateValue, DateFormat dateFormat) {
        super(dateValue, dateFormat);
        this.type = type;
    }

    public LocationDate(LocationDateType type, LocalDateTime localDateTime) {
        super(localDateTime);
        this.type = type;
    }

}

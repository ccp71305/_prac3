package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.inbound.confirmation.types.BCPendingReasonType;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BillOfLadingStatusType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BillOfLadingType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsClassificationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ManifestFilerType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PaymentTermType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportMeansType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import lombok.NoArgsConstructor;

import java.util.HashMap;

@NoArgsConstructor
public final class ConfirmPendingFieldsMap {

    public static HashMap<String, Class> getEnumMap() {
        HashMap<String, Class> map = new HashMap<>();
        // Add all enums
        map.put("bookingState", BookingState.class);
        map.put("bookingResponseType", BookingResponseType.class);
        map.put("moveType", MoveType.class);
        map.put("pendingReason", BCPendingReasonType.class);

        //transactionContact
        map.put("contactType", ContactType.class);

        //complianceDetails
        map.put("filer", ManifestFilerType.class);

        // location
        map.put("locationType", LocationType.class);
        map.put("locationDateType", LocationDateType.class);
        map.put("dateFormat", DateFormat.class);
        map.put("identifierType", LocationIdentifierType.class);

        //charges
        map.put("chargeType", ChargeType.class);
        map.put("paymentTerm", PaymentTermType.class);

        // References
        map.put("referenceType", BCReferenceType.class);

        // parties - TODO when enum
        map.put("partyRole", PartyRole.class);

        // document
        map.put("blType", BillOfLadingType.class);
        map.put("blStatusType", BillOfLadingStatusType.class);

        // Leg
        map.put("stage", TransportStageType.class);
        map.put("mode", TransportModeType.class);
        map.put("means", TransportMeansType.class);

        // Cargo
        map.put("goodsClassificationType", GoodsClassificationType.class);
        map.put("weightType", WeightType.class);
        map.put("volumeType", VolumeType.class);
        map.put("type", GoodsReferenceType.class);

        return map;
    }

    public static HashMap<String, Class> getNumberMap() {
        HashMap<String, Class> map = new HashMap<>();
        // Add all Integer
        map.put("quantity", Integer.class);
        map.put("lineNumber", Long.class);
        map.put("count", Integer.class);
        map.put("volumeValue", Double.class);
        map.put("value", Double.class);
        map.put("packageCount", Integer.class);

        return map;
    }
}

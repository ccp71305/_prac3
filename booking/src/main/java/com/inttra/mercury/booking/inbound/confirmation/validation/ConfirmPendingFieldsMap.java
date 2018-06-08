package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.inbound.confirmation.types.BCPendingReasonType;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.DimensionType;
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
import lombok.Builder;
import lombok.NoArgsConstructor;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

@NoArgsConstructor
public final class ConfirmPendingFieldsMap {

    public static HashMap<String, List<HashMap<String, Class<? extends Enum<?>>>>> getEnumMap() {
        HashMap<String, List<HashMap<String, Class<? extends Enum<?>>>>> map = new HashMap<>();
        // Add all enums
        map.put("bookingState", Collections.singletonList(innerMap("", BookingState.class)));
        map.put("bookingResponseType", Collections.singletonList(innerMap("", BookingResponseType.class)));
        map.put("moveType", Collections.singletonList(innerMap("", MoveType.class)));
        map.put("pendingReason", Collections.singletonList(innerMap("", BCPendingReasonType.class)));

        //transactionContact
        map.put("contactType", Collections.singletonList(innerMap("", ContactType.class)));

        //complianceDetails
        map.put("filer", Collections.singletonList(innerMap("", ManifestFilerType.class)));

        // location
        map.put("locationType", Collections.singletonList(innerMap("", LocationType.class)));
        map.put("dateFormat", Collections.singletonList(innerMap("", DateFormat.class)));
        map.put("identifierType", Collections.singletonList(innerMap("", LocationIdentifierType.class)));

        //charges
        map.put("chargeType", Collections.singletonList(innerMap("", ChargeType.class)));
        map.put("paymentTerm", Collections.singletonList(innerMap("", PaymentTermType.class)));

        // References
        map.put("referenceType", Collections.singletonList(innerMap("", BCReferenceType.class)));

        // parties - TODO when enum
        map.put("partyRole", Collections.singletonList(innerMap("", PartyRole.class)));

        // document
        map.put("blType", Collections.singletonList(innerMap("", BillOfLadingType.class)));
        map.put("blStatusType", Collections.singletonList(innerMap("", BillOfLadingStatusType.class)));

        // Leg
        map.put("stage", Collections.singletonList(innerMap("", TransportStageType.class)));
        map.put("mode", Collections.singletonList(innerMap("", TransportModeType.class)));
        map.put("means", Collections.singletonList(innerMap("", TransportMeansType.class)));

        // Cargo
        map.put("goodsClassificationType", Collections.singletonList(innerMap("", GoodsClassificationType.class)));
        map.put("weightType", Collections.singletonList(innerMap("", WeightType.class)));
        map.put("volumeType", Collections.singletonList(innerMap("", VolumeType.class)));

        List<HashMap<String, Class<? extends Enum<?>>>> sameKeyList = new ArrayList<>();
        sameKeyList.add(innerMap("locationDates", LocationDateType.class));
        sameKeyList.add(innerMap("goodsReferences", GoodsReferenceType.class));
        sameKeyList.add(innerMap("length", DimensionType.class));
        sameKeyList.add(innerMap("width", DimensionType.class));
        sameKeyList.add(innerMap("height", DimensionType.class));

        map.put("type", sameKeyList);

        return map;
    }

    public static HashMap<String, Class> getNumberMap() {
        HashMap<String, Class> map = new HashMap<>();
        // Add all Integer
        map.put("quantity", Integer.class);
        map.put("lineNumber", Long.class);
        //map.put("count", Integer.class); - would be handled with Business Validation
        map.put("volumeValue", Double.class);
        map.put("value", Double.class);
        map.put("packageCount", Integer.class);

        return map;
    }

    private static HashMap<String, Class<? extends Enum<?>>> innerMap (String parentName, Class<? extends Enum<?>> clazz) {
        HashMap<String, Class<? extends Enum<?>>> innerMap = new HashMap<>();
        innerMap.put(parentName, clazz);
        return innerMap;
    }
}

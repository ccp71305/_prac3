package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.Carriage;
import com.e2open.watermill.proto.logistics.CarriageDateType;
import com.e2open.watermill.proto.logistics.CarriageLocationType;
import com.e2open.watermill.proto.logistics.TransportMeansType;
import com.e2open.watermill.proto.logistics.TransportMode;
import com.e2open.watermill.proto.logistics.TransportStageType;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.watermill.commons.support.Json;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class CarriageTransformerTest {
    private final Helper helper = new Helper();

    @Test
    public void shouldMatchTransportLeg() throws Exception {
        ConfirmPendingMessage confirm = Json.fromJsonString(helper.getFileContents("confirm.json"), ConfirmPendingMessage.class);
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        LocationTransformer locationTransformer = new LocationTransformer();
        CarriageTransformer carriageTransformer = new CarriageTransformer(locationTransformer);
        carriageTransformer.transform(confirm.getTransportLegs(), confirmBuilder);
        List<Carriage> legs = confirmBuilder.build().getCarriageList();

        Carriage carriage = legs.get(0);
        assertEquals(TransportStageType.TRANSPORT_STATE_TYPE_PRE_CARRIAGE, carriage.getTransportStage());
        assertEquals("HLCU", carriage.getCarrierScac());
        assertEquals(TransportMode.TRANSPORT_MODE_TYPE_RAIL_TRANSPORT, carriage.getMode());
        assertEquals(TransportMeansType.TRANSPORT_MEANS_TYPE_RAIL, carriage.getMeans());

        assertEquals(CarriageLocationType.PLACE_OF_LOAD, carriage.getStartLocation().getLocationType());
        assertEquals("USBAL", carriage.getStartLocation().getLocation().getIdentifierValue());
        assertEquals(CarriageDateType.CARRIAGE_DATE_TYPE_ESTIMATED_DEPARTURE_DATE, carriage.getStartLocation().getLocationDate(0).getDateType());
        assertEquals(10, carriage.getStartLocation().getLocationDate(0).getDate().getDay());

        assertEquals(CarriageLocationType.PLACE_OF_DISCHARGE, carriage.getEndLocation().getLocationType());
        assertEquals("USLGB", carriage.getEndLocation().getLocation().getIdentifierValue());
        assertEquals(CarriageDateType.CARRIAGE_DATE_TYPE_ESTIMATED_ARRIVAL_DATE, carriage.getEndLocation().getLocationDate(0).getDateType());
        assertEquals(16, carriage.getEndLocation().getLocationDate(0).getDate().getDay());
    }
}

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
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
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
        Assert.assertEquals(TransportStageType.TRANSPORT_STATE_TYPE_PRE_CARRIAGE, carriage.getTransportStage());
        Assert.assertEquals("HLCU", carriage.getCarrierScac());
        Assert.assertEquals(TransportMode.TRANSPORT_MODE_TYPE_RAIL_TRANSPORT, carriage.getMode());
        Assert.assertEquals(TransportMeansType.TRANSPORT_MEANS_TYPE_RAIL, carriage.getMeans());

        Assert.assertEquals(CarriageLocationType.PLACE_OF_LOAD, carriage.getStartLocation().getLocationType());
        Assert.assertEquals("USBAL", carriage.getStartLocation().getLocation().getIdentifierValue());
        Assert.assertEquals(CarriageDateType.CARRIAGE_DATE_TYPE_ESTIMATED_DEPARTURE_DATE, carriage.getStartLocation().getLocationDate(0).getDateType());
        Assert.assertEquals(10, carriage.getStartLocation().getLocationDate(0).getDate().getDay());

        Assert.assertEquals(CarriageLocationType.PLACE_OF_DISCHARGE, carriage.getEndLocation().getLocationType());
        Assert.assertEquals("USLGB", carriage.getEndLocation().getLocation().getIdentifierValue());
        Assert.assertEquals(CarriageDateType.CARRIAGE_DATE_TYPE_ESTIMATED_ARRIVAL_DATE, carriage.getEndLocation().getLocationDate(0).getDateType());
        Assert.assertEquals(16, carriage.getEndLocation().getLocationDate(0).getDate().getDay());
    }
}

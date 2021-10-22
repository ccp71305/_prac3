package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.Leg;
import com.e2open.watermill.proto.logistics.LegDateType;
import com.e2open.watermill.proto.logistics.TransportLegLocationType;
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
public class TransportLegTransformerTest {
    private final Helper helper = new Helper();

    @Test
    public void shouldMatchTransportLeg() throws Exception {
        ConfirmPendingMessage confirm = Json.fromJsonString(helper.getFileContents("confirm.json"), ConfirmPendingMessage.class);
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        LocationTransformer locationTransformer = new LocationTransformer();
        TransportLegTransformer transportLegTransformer = new TransportLegTransformer(locationTransformer);
        transportLegTransformer.transform(confirm.getTransportLegs(), confirmBuilder);
        List<Leg> legs = confirmBuilder.build().getTransportLegsList();
        System.out.println(legs);

        Leg leg = legs.get(0);
        Assert.assertEquals(TransportStageType.TRANSPORT_STATE_TYPE_PRE_CARRIAGE, leg.getTransportStage());
        Assert.assertEquals("HLCU", leg.getCarrierScac());
        Assert.assertEquals(TransportMode.TRANSPORT_MODE_TYPE_RAIL_TRANSPORT, leg.getMode());
        Assert.assertEquals(TransportMeansType.TRANSPORT_MEANS_TYPE_RAIL, leg.getMeans());

        Assert.assertEquals(TransportLegLocationType.PLACE_OF_LOAD, leg.getStartLocation().getLocationType());
        Assert.assertEquals("USBAL", leg.getStartLocation().getLocation().getIdentifierValue());
        Assert.assertEquals(LegDateType.LEG_DATE_TYPE_ESTIMATED_DEPARTURE_DATE, leg.getStartLocation().getLocationDate(0).getDateType());
        Assert.assertEquals(10, leg.getStartLocation().getLocationDate(0).getDate().getDay());

        Assert.assertEquals(TransportLegLocationType.PLACE_OF_DISCHARGE, leg.getEndLocation().getLocationType());
        Assert.assertEquals("USLGB", leg.getEndLocation().getLocation().getIdentifierValue());
        Assert.assertEquals(LegDateType.LEG_DATE_TYPE_ESTIMATED_ARRIVAL_DATE, leg.getEndLocation().getLocationDate(0).getDateType());
        Assert.assertEquals(16, leg.getEndLocation().getLocationDate(0).getDate().getDay());

    }
}

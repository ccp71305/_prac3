package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.BookingConfirmationChangeEvent;
import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.BookingState;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.watermill.commons.support.Json;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class BKConfirmProtobufTransformerTest {
    private final Helper helper = new Helper();

    @Test
    public void shouldMatchCargo() throws Exception {
        ConfirmPendingMessage confirm = Json.fromJsonString(helper.getFileContents("confirm.json"), ConfirmPendingMessage.class);
        LocationTransformer locationTransformer = new LocationTransformer();
        TransportLegTransformer transportLegTransformer = new TransportLegTransformer(locationTransformer);
        EquipmentTransformer equipmentTransformer = new EquipmentTransformer();
        CargoTransformer cargoTransformer = new CargoTransformer();
        BKConfirmProtobufTransformer bkConfirmProtobufTransformer = new BKConfirmProtobufTransformer(cargoTransformer,
                equipmentTransformer, locationTransformer, transportLegTransformer);
        BookingConfirmationChangeEvent transaction = bkConfirmProtobufTransformer.transform(confirm);

        Assert.assertEquals(BookingState.BOOKING_STATE_CONFIRM, transaction.getUpserts(0).getTransaction().getBookingState());
    }
}
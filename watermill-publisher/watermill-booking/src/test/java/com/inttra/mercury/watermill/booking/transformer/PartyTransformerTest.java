package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.BookingConfirmationChangeEvent;
import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.BookingParties;
import com.e2open.watermill.proto.logistics.CargoLine;
import com.e2open.watermill.proto.logistics.PackageDetails;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.watermill.commons.support.Json;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class PartyTransformerTest {
    private final Helper helper = new Helper();

    @Test
    public void shouldMatchBookingAccessParties() throws Exception {
        ConfirmPendingMessage confirm = Json.fromJsonString(helper.getFileContents("confirm.json"), ConfirmPendingMessage.class);
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        PartyTransformer partyTransformer = new PartyTransformer();
        partyTransformer.transform(confirmBuilder, confirm.getParties());
        BookingParties bookingParties = confirmBuilder.build().getPartiesWithAccess();
        Assert.assertEquals("100", bookingParties.getBooker());
        Assert.assertEquals("101", bookingParties.getCarrier());
        Assert.assertEquals("102", bookingParties.getShipper());
        Assert.assertEquals("103", bookingParties.getConsignee());
        Assert.assertEquals("105", bookingParties.getMainNotifyParty());
        Assert.assertEquals("104", bookingParties.getBookingOffice());
        Assert.assertEquals("106", bookingParties.getContractParty());
    }
}
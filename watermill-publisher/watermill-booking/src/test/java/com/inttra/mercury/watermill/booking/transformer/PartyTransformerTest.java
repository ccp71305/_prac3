package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.BookingParties;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.watermill.commons.support.Json;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class PartyTransformerTest {
    private final Helper helper = new Helper();

    @Test
    public void shouldMatchBookingAccessParties() throws Exception {
        ConfirmPendingMessage confirm = Json.fromJsonString(helper.getFileContents("confirm.json"), ConfirmPendingMessage.class);
        BookingConfirmationTransaction.Builder confirmBuilder = BookingConfirmationTransaction.newBuilder();
        PartyTransformer partyTransformer = new PartyTransformer();
        List<TransactionParty> notificationParties = Arrays.asList(TransactionParty.builder().partyRole(PartyRole.MainNotifyParty.toString()).partyINTTRACompanyId("12345").build(),
                TransactionParty.builder().partyRole(PartyRole.MessageRecipient.toString()).partyINTTRACompanyId("56789").build());
        partyTransformer.transform(confirmBuilder, confirm.getParties(), notificationParties);
        BookingParties bookingParties = confirmBuilder.build().getPartiesWithAccess();
        assertEquals("100", bookingParties.getBooker());
        assertEquals("101", bookingParties.getCarrier());
        assertEquals("102", bookingParties.getShipper());
        assertEquals("103", bookingParties.getConsignee());
        assertEquals("12345", bookingParties.getMainNotifyParty());
        assertEquals("104", bookingParties.getBookingOffice());
        assertEquals("106", bookingParties.getContractParty());
    }
}
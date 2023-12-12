package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.BookingConfirmationChangeEvent;
import com.e2open.watermill.proto.logistics.BookingConfirmationTransaction;
import com.e2open.watermill.proto.logistics.BookingParties;
import com.e2open.watermill.proto.logistics.BookingState;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.watermill.booking.model.BookingStateModel;
import com.inttra.mercury.watermill.booking.model.WatermillBookingDetail;
import com.inttra.mercury.watermill.commons.support.Json;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.List;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class BKConfirmProtobufTransformerTest {
    private final Helper helper = new Helper();
    private BKConfirmProtobufTransformer bkConfirmProtobufTransformer;
    private ConfirmPendingMessage confirm;

    List<TransactionParty> notificationParties;

    @Before
    public void setUp() throws Exception {
        LocationTransformer locationTransformer = new LocationTransformer();
        CarriageTransformer carriageTransformer = new CarriageTransformer(locationTransformer);
        EquipmentTransformer equipmentTransformer = new EquipmentTransformer();
        CargoTransformer cargoTransformer = new CargoTransformer();
        PartyTransformer partyTransformer = new PartyTransformer();
        bkConfirmProtobufTransformer = new BKConfirmProtobufTransformer(cargoTransformer,
                equipmentTransformer, locationTransformer, carriageTransformer, partyTransformer);
        confirm = Json.fromJsonString(helper.getFileContents("confirm.json"), ConfirmPendingMessage.class);
        notificationParties = Arrays.asList(TransactionParty.builder().partyRole(PartyRole.MainNotifyParty.toString()).partyINTTRACompanyId("12345").build(),
                TransactionParty.builder().partyRole(PartyRole.MessageRecipient.toString()).partyINTTRACompanyId("56789").build());

    }

    @Test
    public void shouldMatchBookingState() {
        BookingConfirmationChangeEvent transaction = bkConfirmProtobufTransformer.transform(confirm, notificationParties, null);
        Assert.assertEquals(BookingState.BOOKING_STATE_CONFIRM, transaction.getUpserts(0).getTransaction().getBookingState());
    }

    @Test
    public void shouldMatchBookingStateConfirm() throws Exception {
        BookingStateModel bookingStateModel = Json.fromJsonString(helper.getFileContents("confirm.json"), BookingStateModel.class);
        Assert.assertEquals(true, bookingStateModel.getBookingStateValue().isCarrierStatus());
    }

    @Test
    public void shouldMatchBookingStateRequest() throws Exception {
        BookingRequestContract bookingRequestContract=null;
        WatermillBookingDetail bookingDetail = Json.fromJsonString(helper.getFileContents("request.json"), WatermillBookingDetail.class);
        if(bookingDetail.getState().equals(com.inttra.mercury.booking.model.BookingState.REQUEST)){
             bookingRequestContract = (BookingRequestContract) bookingDetail.getPayload();
        }
        Assert.assertEquals(false, bookingRequestContract.getBookingState().isCarrierStatus());
    }

    @Test
    public void shouldMatchPrimaryKey() {
        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setInttraReference("InttraReference");
        BookingConfirmationChangeEvent transaction = bkConfirmProtobufTransformer.transform(confirmPendingMessage, notificationParties, null);
        Assert.assertEquals("InttraReference", transaction.getUpserts(0).getPrimaryKey());
    }

    @Test
    public void shouldMatchBookingAccessParties() {
        BookingConfirmationChangeEvent transaction = bkConfirmProtobufTransformer.transform(confirm, notificationParties, null);
        BookingParties bookingParties = transaction.getUpserts(0).getTransaction().getPartiesWithAccess();
        Assert.assertEquals("100", bookingParties.getBooker());
        Assert.assertEquals("101", bookingParties.getCarrier());
        Assert.assertEquals("102", bookingParties.getShipper());
        Assert.assertEquals("103", bookingParties.getConsignee());
        Assert.assertEquals("12345", bookingParties.getMainNotifyParty());
        Assert.assertEquals("104", bookingParties.getBookingOffice());
        Assert.assertEquals("106", bookingParties.getContractParty());
    }

    @Test
    public void shouldMatchReferences() {
        BookingConfirmationChangeEvent transaction = bkConfirmProtobufTransformer.transform(confirm, notificationParties, null);
        List<BookingConfirmationTransaction.Reference> references = transaction.getUpserts(0).getTransaction().getReferencesList();
        Assert.assertEquals(5, references.size());
    }
}
package com.inttra.mercury.watermill.booking.transformer;

import com.e2open.watermill.proto.logistics.BookingChangeEvent;
import com.e2open.watermill.proto.logistics.BookingState;
import com.googlecode.protobuf.format.JsonFormat;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.watermill.booking.model.BookingStateModel;
import com.inttra.mercury.watermill.booking.model.WatermillBookingDetail;
import com.inttra.mercury.watermill.booking.transformer.bookingtransformer.BKCargoTransformer;
import com.inttra.mercury.watermill.booking.transformer.bookingtransformer.BKCarriageTransformer;
import com.inttra.mercury.watermill.booking.transformer.bookingtransformer.BKEquipmentTransformer;
import com.inttra.mercury.watermill.booking.transformer.bookingtransformer.BKLocationTransformer;
import com.inttra.mercury.watermill.booking.transformer.bookingtransformer.BKPartyTransformer;
import com.inttra.mercury.watermill.booking.transformer.bookingtransformer.BKProtobufTransformer;
import com.inttra.mercury.watermill.commons.support.Json;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
@Slf4j
public class BKProtobufTransformerTest {
    private final Helper helper = new Helper();
    private BKProtobufTransformer bkProtobufTransformer;
    private BookingRequestContract bkRequest;
    private BookingStateModel bookingStateModel;
    String fileContent;
    private  JsonFormat jsonFormat;

    List<TransactionParty> notificationParties;


    @BeforeEach
    public void setUp() throws Exception {
        BKLocationTransformer locationTransformer = new BKLocationTransformer();
        BKCarriageTransformer carriageTransformer = new BKCarriageTransformer(locationTransformer);
        BKEquipmentTransformer equipmentTransformer = new BKEquipmentTransformer();
        BKCargoTransformer cargoTransformer = new BKCargoTransformer();
        BKPartyTransformer partyTransformer = new BKPartyTransformer();
        bkProtobufTransformer = new BKProtobufTransformer(cargoTransformer,
                equipmentTransformer, locationTransformer, carriageTransformer, partyTransformer);
        fileContent=helper.getFileContents("request.json");
        jsonFormat = new JsonFormat();
        notificationParties = Arrays.asList(TransactionParty.builder().partyRole(PartyRole.MainNotifyParty.toString()).partyINTTRACompanyId("12345").build(),
                TransactionParty.builder().partyRole(PartyRole.MessageRecipient.toString()).partyINTTRACompanyId("56789").build());

    }

    @Test
    public void shouldMatchBookingState()  {

        WatermillBookingDetail bookingDetail = Json.fromJsonString(fileContent, WatermillBookingDetail.class);
        BookingChangeEvent transaction = bkProtobufTransformer.transform(bookingDetail, notificationParties, null);
        log.info(jsonFormat.printToString(transaction));
        assertEquals(BookingState.BOOKING_STATE_REQUEST, transaction.getUpserts(0).getTransaction().getBookingState());
    }

    @Test
    public void shouldMatchBookingStateMinFile() throws Exception {
        String minFileContent=helper.getFileContents("request.json");
        WatermillBookingDetail bookingDetail = Json.fromJsonString(minFileContent, WatermillBookingDetail.class);
        BookingChangeEvent transaction = bkProtobufTransformer.transform(bookingDetail, notificationParties, null);
        log.info(jsonFormat.printToString(transaction));
        assertEquals(BookingState.BOOKING_STATE_REQUEST, transaction.getUpserts(0).getTransaction().getBookingState());
    }


    @Test
    public void shouldMatchBookingStateMaxFile() throws Exception {
        String maxFileContent=helper.getFileContents("confirm_max.json");
        WatermillBookingDetail bookingDetail = Json.fromJsonString(maxFileContent, WatermillBookingDetail.class);
        BookingChangeEvent transaction = bkProtobufTransformer.transform(bookingDetail, notificationParties, null);
        log.info(jsonFormat.printToString(transaction));
        assertEquals(BookingState.BOOKING_STATE_CONFIRM, transaction.getUpserts(0).getTransaction().getBookingState());
    }

}
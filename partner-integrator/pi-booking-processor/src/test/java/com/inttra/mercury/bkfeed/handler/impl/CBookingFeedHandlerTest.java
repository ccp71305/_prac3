package com.inttra.mercury.bkfeed.handler.impl;

import static org.mockito.Mockito.mock;

import java.math.BigDecimal;
import java.net.URI;
import java.nio.file.Paths;
import java.util.stream.Collectors;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.bkfeed.dao.BookingFeedDao;
import com.inttra.mercury.bkfeed.service.BookingFeedService;
import com.inttra.mercury.bkfeed.service.BookingService;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.util.CMessageContext;

@ExtendWith(MockitoExtension.class)
public class CBookingFeedHandlerTest {
    private CMessageContext messageContext;
    @Mock
    private BookingFeedDao dao;

    @Mock
    private BookingService bookingService;

    @BeforeEach
    public void setUp() throws Exception {
        bookingService = mock(BookingService.class);
    }

    @Test
    public void shouldMatchRequestPartnerObjectValues() throws Exception {
        messageContext = new CMessageContext();
        messageContext.setPayload(getFileContents("Request.xml"));
        messageContext.setTransactionId(new BigDecimal("1"));
        messageContext.setDataFeedSubType(NDataFeedSubType.resolve("BOOKING_CUSTOMER"));
        (new BookingFeedHandler(new BookingFeedService(dao), bookingService)).processMessage(messageContext);
        ExportBRPartInt exportBRPartInt = (ExportBRPartInt) messageContext.getPartnerObject();
        Assertions.assertThat(exportBRPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getProperties().getBRType().value()).isEqualTo("BookingRequest");
        Assertions.assertThat(exportBRPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getProperties().getBRTransactionState().value().value()).isEqualTo("BookingRequest");
        Assertions.assertThat(exportBRPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getProperties().getMoveType().value()).isEqualTo("DoorToDoor");
        Assertions.assertThat(exportBRPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getDetails().getParties().getParty().size()).isEqualTo(4);
        Assertions.assertThat(exportBRPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getDetails()
                .getTransport().getLeg().get(0).getCarrierSCAC()).isEqualTo("CA20");
    }

    @Test
    public void shouldMatchAmendPartnerObjectValues() throws Exception {
        messageContext = new CMessageContext();
        messageContext.setPayload(getFileContents("Amend.xml"));
        messageContext.setTransactionId(new BigDecimal("1"));
        messageContext.setDataFeedSubType(NDataFeedSubType.resolve("BOOKING_CUSTOMER"));
        (new BookingFeedHandler(new BookingFeedService(dao), bookingService)).processMessage(messageContext);
        ExportBRPartInt exportBRPartInt = (ExportBRPartInt) messageContext.getPartnerObject();
        Assertions.assertThat(exportBRPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getProperties().getBRType().value()).isEqualTo("BookingRequest");
        Assertions.assertThat(exportBRPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getProperties().getBRTransactionState().value().value()).isEqualTo("BookingAmendment");
        Assertions.assertThat(exportBRPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getProperties().getMoveType().value()).isEqualTo("PortToPort");
        Assertions.assertThat(exportBRPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getDetails().getParties().getParty().size()).isEqualTo(9);
    }

    @Test
    public void shouldMatchCancelPartnerObjectValues() throws Exception {
        messageContext = new CMessageContext();
        messageContext.setPayload(getFileContents("Cancel.xml"));
        messageContext.setTransactionId(new BigDecimal("1"));
        messageContext.setDataFeedSubType(NDataFeedSubType.resolve("BOOKING_CUSTOMER"));
        (new BookingFeedHandler(new BookingFeedService(dao), bookingService)).processMessage(messageContext);
        ExportBRPartInt exportBRPartInt = (ExportBRPartInt) messageContext.getPartnerObject();
        Assertions.assertThat(exportBRPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getProperties().getBRType().value()).isEqualTo("BookingRequest");
        Assertions.assertThat(exportBRPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getProperties().getBRTransactionState().value().value()).isEqualTo("BookingCancellation");
        Assertions.assertThat(exportBRPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getDetails().getReferences().getReference().get(0).getValue()).isEqualTo("5345368");
    }

    @Test
    public void shouldMatchConfirmPartnerObjectValues() throws Exception {
        messageContext = new CMessageContext();
        messageContext.setPayload(getFileContents("Confirm.xml"));
        messageContext.setTransactionId(new BigDecimal("1"));
        messageContext.setDataFeedSubType(NDataFeedSubType.resolve("BOOKING_CARRIER"));
        (new BookingFeedHandler(new BookingFeedService(dao), bookingService)).processMessage(messageContext);
        ExportBCPartInt exportBCPartInt = (ExportBCPartInt) messageContext.getPartnerObject();

        Assertions.assertThat(exportBCPartInt
                .getTransactions()
                .getTransaction()
                .getCoreTransactionType().value().value()).isEqualTo("BookingConfirmation");
        Assertions.assertThat(exportBCPartInt
                .getTransactions()
                .getTransaction()
                .getContent().getProperties().getBCTransactionState().value().value()).isEqualTo("BookingConfirmation");
        Assertions.assertThat(exportBCPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getProperties().getMoveType().value()).isEqualTo("PortToPort");
        Assertions.assertThat(exportBCPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getDetails().getParties().getParty().size()).isEqualTo(5);
        Assertions.assertThat(exportBCPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getDetails()
                .getTransport().getLeg().get(0).getCarrierSCAC()).isEqualTo("SCAC");
    }

    @Test
    public void shouldMatchDeclinePartnerObjectValues() throws Exception {
        messageContext = new CMessageContext();
        messageContext.setPayload(getFileContents("Decline.xml"));
        messageContext.setTransactionId(new BigDecimal("1"));
        messageContext.setDataFeedSubType(NDataFeedSubType.resolve("BOOKING_CARRIER"));
        (new BookingFeedHandler(new BookingFeedService(dao), bookingService)).processMessage(messageContext);
        ExportBCPartInt exportBCPartInt = (ExportBCPartInt) messageContext.getPartnerObject();

        Assertions.assertThat(exportBCPartInt
                .getTransactions()
                .getTransaction()
                .getCoreTransactionType().value().value()).isEqualTo("BookingConfirmation");
        Assertions.assertThat(exportBCPartInt
                .getTransactions()
                .getTransaction()
                .getContent().getProperties().getBCTransactionState().value().value()).isEqualTo("BookingDeclination");
        Assertions.assertThat(exportBCPartInt
                .getTransactions()
                .getTransaction()
                .getContent()
                .getDetails().getReferences().getReference().get(0).getValue()).isEqualTo("01CI0478_BN08");
    }


    private String getFileContents(String fileName) throws Exception {
        URI fileLocation = this.getClass().getClassLoader().getResource(fileName).toURI();
        return java.nio.file.Files.lines(Paths.get(fileLocation)).collect(
                Collectors.joining());
    }
}

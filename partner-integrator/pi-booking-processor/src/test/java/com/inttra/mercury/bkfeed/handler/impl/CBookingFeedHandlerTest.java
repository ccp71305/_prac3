package com.inttra.mercury.bkfeed.handler.impl;

import com.inttra.mercury.bkfeed.dao.CBookingFeedDao;
import com.inttra.mercury.bkfeed.service.BookingPersistanceService;
import com.inttra.mercury.bkfeed.service.CBookingFeedService;
import com.inttra.mercury.bkfeed.transform.BookingTransformer;
import com.inttra.mercury.bkfeed.transform.ContractTransformer;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.util.CMessageContext;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.net.URI;
import java.nio.file.Paths;
import java.util.stream.Collectors;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class CBookingFeedHandlerTest {
    private CMessageContext messageContext;
    @Mock
    private CBookingFeedDao dao;

    @Mock
    private BookingPersistanceService persistanceService;

    @Mock
    private BookingTransformer bookingTransformer;

    @Before
    public void setUp() throws Exception {
        persistanceService = mock(BookingPersistanceService.class);
        bookingTransformer = mock(BookingTransformer.class);
        ContractTransformer contractTransformer = mock(ContractTransformer.class);

        when(bookingTransformer.getContractTransformer(Mockito.any())).thenReturn(contractTransformer);
        when(contractTransformer.getBookingMessage()).thenReturn(new BookingDetail());

    }

    @Test
    public void shouldMatchRequestPartnerObjectValues() throws Exception {
        messageContext = new CMessageContext();
        messageContext.setPayload(getFileContents("Request.xml"));
        messageContext.setTransactionId(new BigDecimal("1"));
        messageContext.setDataFeedSubType(NDataFeedSubType.resolve("BOOKING_CUSTOMER"));
        (new CBookingFeedHandler(new CBookingFeedService(dao), persistanceService, bookingTransformer)).processMessage(messageContext);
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
        (new CBookingFeedHandler(new CBookingFeedService(dao), persistanceService, bookingTransformer)).processMessage(messageContext);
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
        (new CBookingFeedHandler(new CBookingFeedService(dao), persistanceService, bookingTransformer)).processMessage(messageContext);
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
        (new CBookingFeedHandler(new CBookingFeedService(dao), persistanceService, bookingTransformer)).processMessage(messageContext);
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
        (new CBookingFeedHandler(new CBookingFeedService(dao), persistanceService, bookingTransformer)).processMessage(messageContext);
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

package com.inttra.mercury.csbooking.service.mapper;

import com.amberroad.cargoscreening.CARGOSCREENINGINBOUNDV1;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.util.Json;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.xmlunit.builder.DiffBuilder;
import org.xmlunit.builder.Input;
import org.xmlunit.diff.Diff;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import java.io.StringWriter;
import java.net.URI;
import java.nio.file.Paths;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

import static java.time.ZoneOffset.UTC;
import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class BookingMapperTest {
    @Test
    public void shouldMatchBookingRequest() throws Exception {
        //given
        Clock currentDate = Clock.fixed(Instant.parse("2020-01-20T23:15:30.00Z"), UTC);
        BookingMapper mapper = new BookingMapper(new LocationMapper(), new PartnerMapper(), new LineMapper(), currentDate);
        BookingDetail detail = mock(BookingDetail.class);
        BookingRequestContract request = Json.fromJsonString(getFileContents("Request.json"),
                BookingRequestContract.class);
        when(detail.getPayload()).thenReturn(request);
        Audit audit = new Audit();

        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
        String date = "2020-01-20T23:15:30+01:00";
        OffsetDateTime date1 = OffsetDateTime.parse(date, dateTimeFormatter);

        audit.setCreatedDateUtc(date1);
        when(detail.getAudit()).thenReturn(audit);
        when(detail.getState()).thenReturn(BookingState.REQUEST);

        //when
        CARGOSCREENINGINBOUNDV1 cargoscreeninginboundv1 = mapper.buildRequest(detail);

        //then
        Diff myDiff = DiffBuilder.compare(Input.fromString(getXMLContent(cargoscreeninginboundv1))).withTest(Input.fromString(getFileContents("CargoScreenAPI_BK_Request.xml")))
                .checkForSimilar()
                .ignoreWhitespace()
                .build();
        assertFalse("Difference -> " + myDiff.toString(), myDiff.hasDifferences());
    }

    @Test
    public void shouldMatchBookingConfirm() throws Exception {
        //given
        Clock currentDate = Clock.fixed(Instant.parse("2020-01-20T23:15:30.00Z"), UTC);
        BookingMapper mapper = new BookingMapper(new LocationMapper(), new PartnerMapper(), new LineMapper(), currentDate);
        BookingDetail detail = mock(BookingDetail.class);
        ConfirmPendingMessage confirm = Json.fromJsonString(getFileContents("Confirm.json"),
                ConfirmPendingMessage.class);
        when(detail.getPayload()).thenReturn(confirm);
        when(detail.getState()).thenReturn(BookingState.CONFIRM);

        //when
        CARGOSCREENINGINBOUNDV1 cargoscreeninginboundv1 = mapper.buildRequest(detail);

        //then
        Diff myDiff = DiffBuilder.compare(Input.fromString(getXMLContent(cargoscreeninginboundv1))).withTest(Input.fromString(getFileContents("CargoScreenAPI_BK_Confirm.xml")))
                .checkForSimilar()
                .ignoreWhitespace()
                .build();
        assertFalse("Difference -> " + myDiff.toString(), myDiff.hasDifferences());
    }

    private String getFileContents(String fileName) throws Exception {
        URI fileLocation = this.getClass().getClassLoader().getResource(fileName).toURI();
        return java.nio.file.Files.lines(Paths.get(fileLocation)).collect(
                Collectors.joining());
    }

    private String getXMLContent(CARGOSCREENINGINBOUNDV1 inbound) {
        JAXBContext context = null;
        try {
            context = JAXBContext.newInstance(CARGOSCREENINGINBOUNDV1.class);
            Marshaller mar = context.createMarshaller();
            mar.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
            StringWriter payloadWriter = new StringWriter();
            mar.marshal(inbound, payloadWriter);
            return payloadWriter.toString();
        } catch (JAXBException e) {
            e.printStackTrace();
        }
        return null;
    }
}


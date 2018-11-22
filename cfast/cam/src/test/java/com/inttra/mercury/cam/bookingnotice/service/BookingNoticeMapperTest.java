package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.model.Party;
import com.inttra.mercury.cam.bookingnotice.model.Reference;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.redshift.model.BookingRecord;
import com.inttra.mercury.cam.redshift.model.ContainerRecord;
import com.inttra.mercury.cam.redshift.model.PartyRecord;
import com.inttra.mercury.cam.redshift.model.ReferenceRecord;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.Optional;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class BookingNoticeMapperTest {

    private static final Integer CARRIER_COMPANY_ID = 800000;
    private static final String MAERSK_SCAC = "MAEU";
    private static final Integer PARENT_INTTRA_COMPANY_ID = 896990;
    private static final Integer PARENT_PARTICIPANT_ID = 190;

    @Mock
    private NetworkParticipantServiceClient networkParticipantClientMock;
    @InjectMocks
    private BookingNoticeMapper mapper;

    @Before
    public void setUp() {
        initNetworkParticipantClientMock();
    }

    @Test
    public void shouldMapBookingRecordToBookingNotice() {
        //given
        NetworkParticipant participant = createParticipant(PARENT_PARTICIPANT_ID, PARENT_PARTICIPANT_ID, PARENT_INTTRA_COMPANY_ID);
        BookingRecord booking = createBookingRecord(PARENT_INTTRA_COMPANY_ID);

        //when
        BookingNotice notice = mapper.map(booking, singletonMap(PARENT_INTTRA_COMPANY_ID, participant));

        //then
        assertThat(notice.getState()).isEqualTo("Confirm");
        assertThat(notice.getCarrier()).isNotNull();
        assertThat(notice.getCarrier().getScac()).isEqualTo(MAERSK_SCAC);
        assertThat(notice.getParties())
                .hasSize(1).containsExactly(
                new Party("Consignor", "DHL LOGISTIKA DOO", null, 917958));
        assertThat(notice.getFirstMainCarriage()).isNotNull();
        assertThat(notice.getFirstMainCarriage().getPortOfLoadUNLoc()).isEqualTo("SIKOP");
        assertThat(notice.getFirstMainCarriage().getEstimatedDepartureDateTimeUTC()).isEqualTo("2017-01-31T07:00:00");
        assertThat(notice.getFirstMainCarriage().getVesselName()).isEqualTo("GERDA MAERSK");
        assertThat(notice.getFirstMainCarriage().getVoyageNumber()).isEqualTo("714E");
        assertThat(notice.getContainers())
                .hasSize(1).containsExactly(new Container("42G1", 1));
        assertThat(notice.getReferences())
                .hasSize(2).containsExactly(
                new Reference("CarrierBookingNumber", "868501702"),
                new Reference("CarrierContractNumber", "7911980"));
        assertThat(notice.getLastMainCarriage()).isNotNull();
        assertThat(notice.getLastMainCarriage().getPortOfDischargeUNLoc()).isEqualTo("EGPSE");

        //Not mapped yet
        assertThat(notice.getFirstMainCarriage().getLloydsCode()).isNullOrEmpty();
        assertThat(notice.getFirstMainCarriage().getServiceName()).isNullOrEmpty();
    }

    @Test
    public void shouldSetParentParticipantAsBookerId() {
        //given
        Integer bookerInttraId = 54325;

        NetworkParticipant participant = createParticipant(256, PARENT_PARTICIPANT_ID, bookerInttraId);
        BookingRecord booking = createBookingRecord(bookerInttraId);

        //when
        BookingNotice notice = mapper.map(booking, singletonMap(bookerInttraId, participant));

        //then
        assertThat(notice.getBookerParticipantId()).isEqualTo(PARENT_PARTICIPANT_ID);
    }

    @Test
    public void shouldNotSetScacIfNotPresent() {
        //given
        BookingRecord booking = createBookingRecord(PARENT_INTTRA_COMPANY_ID);
        booking.setCarrierCompanyId(CARRIER_COMPANY_ID);
        given(networkParticipantClientMock.getNetworkParticipantByInttraCompanyId(CARRIER_COMPANY_ID)).willReturn(Optional.empty());

        //when
        BookingNotice notice = mapper.map(booking, singletonMap(PARENT_INTTRA_COMPANY_ID, createParticipant(PARENT_PARTICIPANT_ID, PARENT_PARTICIPANT_ID, PARENT_INTTRA_COMPANY_ID)));

        //then
        assertThat(notice.getCarrier()).isNotNull();
        assertThat(notice.getCarrier().getScac()).isNullOrEmpty();
    }

    private void initNetworkParticipantClientMock() {
        NetworkParticipant maerskParticipant = new NetworkParticipant(1, "Maersk", CARRIER_COMPANY_ID, MAERSK_SCAC, 1, emptyList());
        given(networkParticipantClientMock.getNetworkParticipantByInttraCompanyId(eq(CARRIER_COMPANY_ID))).willReturn(Optional.of(maerskParticipant));
    }

    private BookingRecord createBookingRecord(int bookerCompanyId) {
        BookingRecord booking = new BookingRecord();
        booking.setBookingId(1047998929L);
        booking.setStatusId(3);
        booking.setStatusDescription("Confirmed");
        booking.setBookerCompanyId(bookerCompanyId);
        booking.setCarrierCompanyId(CARRIER_COMPANY_ID);
        booking.setMainPortOfLoadUnlocode("SIKOP");
        booking.setMainEstimatedDepartureDateTime(LocalDateTime.of(2017, 1, 31, 7, 0, 0));
        booking.setMainTransportName("GERDA MAERSK");
        booking.setMainConveyanceNumber("714E");
        booking.setMainPortOfDischargeUnlocode("EGPSE");
        booking.setReferences(asList(
                new ReferenceRecord("868501702", 3, "Carrier AllocationBooking Reference"),
                new ReferenceRecord("7911980", 6, "Contract Number")));
        booking.setParties(singletonList(new PartyRecord(3, 917958, "DHL LOGISTIKA DOO")));
        booking.setContainers(singletonList(new ContainerRecord("42G1", 1)));
        return booking;
    }

    private NetworkParticipant createParticipant(int id, int parentId, int inttraId) {
        return new NetworkParticipant(id, "", inttraId, "", parentId, emptyList());
    }
}
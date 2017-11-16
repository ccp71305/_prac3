package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Carrier;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.model.FirstMainCarriage;
import com.inttra.mercury.cam.bookingnotice.model.LastMainCarriage;
import com.inttra.mercury.cam.bookingnotice.model.Party;
import com.inttra.mercury.cam.bookingnotice.model.Reference;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.redshift.model.BookingRecord;
import com.inttra.mercury.cam.redshift.model.BookingState;
import com.inttra.mercury.cam.redshift.model.PartyType;
import com.inttra.mercury.cam.redshift.model.ReferenceType;

import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

public class BookingNoticeMapper {

    private final NetworkParticipantServiceClient networkParticipantsClient;

    @Inject
    public BookingNoticeMapper(NetworkParticipantServiceClient networkParticipantsClient) {
        this.networkParticipantsClient = networkParticipantsClient;
    }

    public BookingNotice map(BookingRecord booking) {

        Carrier carrier = getCarrier(booking);
        FirstMainCarriage firstMainCarriage = getFirstMainCarriage(booking);
        LastMainCarriage lastMainCarriage = geLastMainCarriage(booking);
        List<Container> containers = getContainers(booking);

        BookingNotice bookingNotice = new BookingNotice();
        bookingNotice.setState(BookingState.getById(booking.getStatusId()).getCode());
        bookingNotice.setSource(BookingNoticeSourceType.INTTRA.name());
        bookingNotice.setCreatedDateTimeUTC(booking.getDateOfIssue());
        bookingNotice.setBookerParticipantId(getBookerParitipantId(booking.getBookerCompanyId()));
        bookingNotice.setCarrier(carrier);
        bookingNotice.setInttraReference(booking.getInttraReference());
        bookingNotice.setFirstMainCarriage(firstMainCarriage);
        bookingNotice.setLastMainCarriage(lastMainCarriage);
        bookingNotice.setContainers(containers);
        bookingNotice.setReferences(getReferences(booking));
        bookingNotice.setParties(getParties(booking));
        return bookingNotice;
    }

    private List<Party> getParties(BookingRecord booking) {
        return booking.getParties().stream().map(p -> {
            String partyType = PartyType.getById(p.getPartyTypeId()).getCode();
            String partyName = p.getCompanyName();
            Integer inttraCompanyId = p.getCompanyId();
            return new Party(partyType, partyName, null, inttraCompanyId);
        }).collect(toList());
    }

    private List<Reference> getReferences(BookingRecord booking) {
        return booking.getReferences().stream().map(referenceRecord -> {
            String type = ReferenceType.getById(referenceRecord.getReferenceTypeId()).getCode();
            String value = referenceRecord.getReferenceNumber();
            return new Reference(type, value);
        }).collect(toList());
    }

    private List<Container> getContainers(BookingRecord booking) {
        return booking.getContainers().stream()
                .map(c -> new Container(c.getContainerISOCode(), c.getContainerCount()))
                .collect(toList());
    }

    private FirstMainCarriage getFirstMainCarriage(BookingRecord booking) {
        FirstMainCarriage firstMainCarriage = new FirstMainCarriage();
        firstMainCarriage.setVesselName(booking.getMainTransportName());
        firstMainCarriage.setVoyageNumber(booking.getMainConveyanceNumber());
        Optional.ofNullable(booking.getMainEstimatedDepartureDateTime())
                .ifPresent(dateTime -> firstMainCarriage.setEstimatedDepartureDateTimeUTC(dateTime));
        firstMainCarriage.setPortOfLoadUNLoc(booking.getMainPortOfLoadUnlocode());
        return firstMainCarriage;
    }

    private LastMainCarriage geLastMainCarriage(BookingRecord booking) {
        LastMainCarriage lastMainCarriage = new LastMainCarriage();
        lastMainCarriage.setPortOfDischargeUNLoc(booking.getMainPortOfDischargeUnlocode());
        return lastMainCarriage;
    }

    private Carrier getCarrier(BookingRecord booking) {
        Carrier carrier = new Carrier();
        networkParticipantsClient.getNetworkParticipantByInttraCompanyId(booking.getCarrierCompanyId())
                .map(NetworkParticipant::getScacCode).ifPresent(carrier::setScac);
        return carrier;
    }

    private String getBookerParitipantId(Integer inttraCompanyId) {
        Optional<NetworkParticipant> networkParticipant = networkParticipantsClient.getNetworkParticipantByInttraCompanyId(inttraCompanyId);
        if (networkParticipant.isPresent()) {
            return networkParticipant.get().getGlobalParentId() != null ?
                    networkParticipant.get().getGlobalParentId().toString() :
                    null;
        } else {
            throw new RuntimeException("No Booker Participant Found");
        }
    }
}

package com.inttra.mercury.cam.bookingnotice.service;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.config.ContainerAllocationConfig;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.redshift.mapper.BookingRepository;
import com.inttra.mercury.cam.redshift.model.BookingRecord;
import com.inttra.mercury.cam.redshift.model.BookingState;
import com.inttra.mercury.cam.redshift.model.PartyType;
import com.inttra.mercury.cam.redshift.model.ReferenceType;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static com.inttra.mercury.cam.redshift.model.BookingState.AMEND;
import static com.inttra.mercury.cam.redshift.model.BookingState.CANCEL;
import static com.inttra.mercury.cam.redshift.model.BookingState.CONFIRM;
import static com.inttra.mercury.cam.redshift.model.BookingState.DECLINE;
import static com.inttra.mercury.cam.redshift.model.BookingState.REQUEST;
import static com.inttra.mercury.cam.redshift.model.PartyType.Consignee;
import static com.inttra.mercury.cam.redshift.model.PartyType.Shipper;
import static com.inttra.mercury.cam.redshift.model.ReferenceType.CarrierBookingNumber;
import static com.inttra.mercury.cam.redshift.model.ReferenceType.CarrierContractNumber;
import static com.inttra.mercury.cam.redshift.model.ReferenceType.ConsigneeReference;
import static com.inttra.mercury.cam.redshift.model.ReferenceType.FFReferenceNumber;
import static com.inttra.mercury.cam.redshift.model.ReferenceType.ShipperReferenceNumber;
import static java.util.stream.Collectors.toList;

@Singleton
public class BookingLoaderService {

    private final BookingRepository bookingRepository;

    private final List<Integer> loadableReferenceTypes;
    private final List<Integer> loadablePartyTypes;
    private final List<Integer> loadableBookingStates;
    private final List<Integer> knownGlobalCompanyIds;
    private final NetworkParticipantServiceClient networkParticipantsClient;
    private final BookingNoticeMapper bookingNoticeMapper;

    private Supplier<List<Integer>> knownCompanyIdsSupplier = this::loadKnownCompanyIds;

    @Inject
    public BookingLoaderService(BookingRepository bookingRepository,
                                BookingNoticeMapper bookingNoticeMapper,
                                NetworkParticipantServiceClient networkParticipantsClient,
                                ContainerAllocationConfig config) {

        this.bookingRepository = bookingRepository;
        this.knownGlobalCompanyIds = config.getParentCompanyInttraIds();
        this.networkParticipantsClient = networkParticipantsClient;
        this.bookingNoticeMapper = bookingNoticeMapper;

        loadableReferenceTypes = Stream.of(
                FFReferenceNumber,
                CarrierContractNumber,
                CarrierBookingNumber,
                ShipperReferenceNumber,
                ConsigneeReference)
                .map(ReferenceType::getId)
                .collect(toList());

        loadableBookingStates = Stream.of(REQUEST, CONFIRM, AMEND, CANCEL, DECLINE).map(BookingState::getId)
                .collect(toList());

        loadablePartyTypes = Stream.of(Consignee, Shipper).map(PartyType::getId)
                .collect(toList());
    }

    public List<BookingNotice> loadBookings(List<Integer> processIdList) {
        if (processIdList.isEmpty()) {
            return Collections.emptyList();
        }

        List<Integer> knownBookerIds = knownCompanyIdsSupplier.get();

        Preconditions.checkArgument(!knownBookerIds.isEmpty(), "No companies are eligible for bookings submission");

        List<BookingRecord> bookingRecords = bookingRepository
                .select(processIdList, knownBookerIds, loadableBookingStates, loadableReferenceTypes, loadablePartyTypes);

        return bookingRecords.parallelStream()
                .map(bookingNoticeMapper::map)
                .collect(toList());
    }

    private List<Integer> loadKnownCompanyIds() {
        List<Integer> parentIds = knownGlobalCompanyIds.parallelStream()
                .map(networkParticipantsClient::getNetworkParticipantByInttraCompanyId)
                .flatMap(optionalParticipant -> optionalParticipant
                        .map(optional -> Stream.of(optional.getId())).orElseGet(Stream::empty))
                .collect(toList());

        List<Integer> childCompanies = parentIds.parallelStream()
                .flatMap(id -> networkParticipantsClient.findNetworkParticipantsByGlobalParentId(id).stream())
                .map(NetworkParticipant::getInttraCompanyId)
                .collect(toList());

        List<Integer> result = ImmutableList.<Integer>builder()
                .addAll(knownGlobalCompanyIds)
                .addAll(childCompanies).build();

        knownCompanyIdsSupplier = () -> result;
        return result;
    }

}

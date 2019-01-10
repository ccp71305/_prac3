package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Carrier;
import com.inttra.mercury.cam.bookingnotice.model.FirstMainCarriage;
import com.inttra.mercury.cam.bookingnotice.model.LastMainCarriage;
import com.inttra.mercury.cam.bookingnotice.model.Reference;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.redshift.model.ReferenceType;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBooking;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import com.inttra.mercury.cam.supply.service.SupplyService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class SupplyMatcherTest {

    public static final String PORT_OF_LOAD_UNLOC = "SIKOP";
    public static final String PORT_OF_DISCHARGE_UNLOC = "SLFNA";
    public static final int PORT_OF_LOAD_ID = 11;
    public static final int PORT_OF_DISCHARGE_ID = 22;

    public static final String MAERSK_SCAC = "MAEU";
    public static final int MAERSK_PARTICIPANT_ID = 5;
    public static final int MAERSK_SERVICE_ID = 15;
    public static final String MAERSK_CONTRACT_NUMBER = "1234567";

    public static final LocalDateTime DEPARTURE_DATE_TIME_UTC = LocalDateTime.parse("2018-03-23T10:15:30");
    public static final YearAndWeek YEAR_AND_WEEK = new YearAndWeek(DEPARTURE_DATE_TIME_UTC);

    @Mock
    private CarrierServiceServiceClient carrierServiceClientMock;
    @Mock
    private SupplyService supplyServiceMock;
    @Mock
    private GeographyClient geographyClientMock;
    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClientMock;
    @Mock
    private SupplyMatchPrioritizer supplyMatchPrioritizerMock;

    @InjectMocks
    private SupplyMatcher supplyFinder;

    private TenantContext tenantContext;

    @Before
    public void setUp() {
        initGeographyClientMock();
        initNetworkParticipantClientMock();
        initCarrierServiceClientMock();
        tenantContext = mock(TenantContext.class);
        given(supplyMatchPrioritizerMock.getBestMatch(anyList(), any(BookingNotice.class))).willAnswer(invocation -> {
            List<Supply> supplyMatches = invocation.getArgument(0);
            if (supplyMatches.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(supplyMatches.get(0));
        });
    }

    @Test
    public void shouldReturnSupplyMatch() {
        //given
        Supply supply = createSupply(MAERSK_SERVICE_ID, MAERSK_PARTICIPANT_ID, MAERSK_CONTRACT_NUMBER);

        given(supplyServiceMock.findRange(tenantContext, YEAR_AND_WEEK, YEAR_AND_WEEK)).willReturn(singletonList(supply));

        BookingNotice bookingNotice = createBookingNotice(
                MAERSK_SCAC, DEPARTURE_DATE_TIME_UTC, PORT_OF_LOAD_UNLOC, PORT_OF_DISCHARGE_UNLOC, MAERSK_CONTRACT_NUMBER);

        //when
        SupplyMatchPredicate matchPredicate = supplyFinder.getMatchPredicate(bookingNotice);
        Optional<Supply> matchedSupply = supplyFinder.findSupply(tenantContext, bookingNotice, matchPredicate);

        //then
        assertThat(matchedSupply).isPresent();
        assertThat(matchedSupply.get()).isSameAs(supply);
    }

    @Test
    public void shouldFilterSuppliesByService() {
        //given
        int nonMatchingServiceId = 58;

        Supply supply = createSupply(nonMatchingServiceId, MAERSK_PARTICIPANT_ID, MAERSK_CONTRACT_NUMBER);

        given(supplyServiceMock.findRange(tenantContext, YEAR_AND_WEEK, YEAR_AND_WEEK)).willReturn(singletonList(supply));

        BookingNotice bookingNotice = createBookingNotice(
                MAERSK_SCAC, DEPARTURE_DATE_TIME_UTC, PORT_OF_LOAD_UNLOC, PORT_OF_DISCHARGE_UNLOC, MAERSK_CONTRACT_NUMBER);

        //when
        SupplyMatchPredicate matchPredicate = supplyFinder.getMatchPredicate(bookingNotice);
        Optional<Supply> matchedSupply = supplyFinder.findSupply(tenantContext, bookingNotice, matchPredicate);

        //then
        assertThat(matchedSupply).isNotPresent();
    }

    @Test
    public void shouldFilterSuppliesByContractNumber() {
        //given
        String nonMatchingContractNumber = "4362327";

        Supply supply = createSupply(MAERSK_SERVICE_ID, MAERSK_PARTICIPANT_ID, nonMatchingContractNumber);

        given(supplyServiceMock.findRange(tenantContext, YEAR_AND_WEEK, YEAR_AND_WEEK)).willReturn(singletonList(supply));

        BookingNotice bookingNotice = createBookingNotice(
                MAERSK_SCAC, DEPARTURE_DATE_TIME_UTC, PORT_OF_LOAD_UNLOC, PORT_OF_DISCHARGE_UNLOC, MAERSK_CONTRACT_NUMBER);

        //when
        SupplyMatchPredicate matchPredicate = supplyFinder.getMatchPredicate(bookingNotice);
        Optional<Supply> supplyMatches = supplyFinder.findSupply(tenantContext, bookingNotice, matchPredicate);

        //then
        assertThat(supplyMatches).isNotPresent();
    }

    @Test
    public void shouldFilterSuppliesByPort() {
        //given
        Supply supply = createSupply(MAERSK_SERVICE_ID, MAERSK_PARTICIPANT_ID, MAERSK_CONTRACT_NUMBER);
        supply.getDetails().setSupplyBy(SupplyBy.PORT);
        supply.setPort(Seaport.builder().locationId(PORT_OF_LOAD_ID + 1).build());
        given(supplyServiceMock.findRange(tenantContext, YEAR_AND_WEEK, YEAR_AND_WEEK)).willReturn(singletonList(supply));
        BookingNotice bookingNotice = createBookingNotice(
                MAERSK_SCAC, DEPARTURE_DATE_TIME_UTC, PORT_OF_LOAD_UNLOC, PORT_OF_DISCHARGE_UNLOC, MAERSK_CONTRACT_NUMBER);

        //when
        SupplyMatchPredicate matchPredicate = supplyFinder.getMatchPredicate(bookingNotice);
        Optional<Supply> supplyMatches = supplyFinder.findSupply(tenantContext, bookingNotice, matchPredicate);

        //then
        assertThat(supplyMatches).isNotPresent();
    }

    @Test
    public void shouldFilterSuppliesByCarrier() {
        //given
        int nonMatchingCarrierId = 98;

        Supply supply = createSupply(MAERSK_SERVICE_ID, nonMatchingCarrierId, MAERSK_CONTRACT_NUMBER);

        given(supplyServiceMock.findRange(tenantContext, YEAR_AND_WEEK, YEAR_AND_WEEK)).willReturn(singletonList(supply));

        BookingNotice bookingNotice = createBookingNotice(
                MAERSK_SCAC, DEPARTURE_DATE_TIME_UTC, PORT_OF_LOAD_UNLOC, PORT_OF_DISCHARGE_UNLOC, MAERSK_CONTRACT_NUMBER);

        //when
        SupplyMatchPredicate matchPredicate = supplyFinder.getMatchPredicate(bookingNotice);
        Optional<Supply> supplyMatches = supplyFinder.findSupply(tenantContext, bookingNotice, matchPredicate);

        //then
        assertThat(supplyMatches).isNotPresent();
    }

    @Test
    public void shouldFilterExistingBooking() {
        //given
        BookingNotice bookingNotice = createBookingNotice(
                MAERSK_SCAC, DEPARTURE_DATE_TIME_UTC, PORT_OF_LOAD_UNLOC, PORT_OF_DISCHARGE_UNLOC, MAERSK_CONTRACT_NUMBER);
        Supply supply = createSupply(MAERSK_SERVICE_ID, MAERSK_PARTICIPANT_ID, MAERSK_CONTRACT_NUMBER);
        SupplyBooking supplyBooking = SupplyBooking.builder()
                .fFReferenceNumber(bookingNotice.getFreightForwarderReference()).build();
        supply.setBookings(Collections.singletonList(supplyBooking));
        given(supplyServiceMock.findRange(tenantContext, YEAR_AND_WEEK, YEAR_AND_WEEK)).willReturn(singletonList(supply));

        //when
        SupplyMatchPredicate matchPredicate = supplyFinder.getMatchPredicate(bookingNotice);
        Optional<Supply> matchedSupply = supplyFinder.findSupply(tenantContext, bookingNotice, matchPredicate);

        //then
        assertThat(matchedSupply).isNotPresent();
    }

    private Supply createSupply(int serviceId, int carrierParticipantId, String contractNumber) {
        Supply supply = new Supply();
        SupplyDetails details = new SupplyDetails();
        supply.setDetails(details);
        supply.getDetails().setServiceId(serviceId);
        supply.getDetails().setCarrierParticipantId(carrierParticipantId);
        supply.getDetails().setContractNumber(contractNumber);
        return supply;
    }

    private BookingNotice createBookingNotice(String carrierScac, LocalDateTime departureDateTimeUtc, String portOfLoadUnloc,
                                              String portOfDischargeUnloc, String contractNumber) {
        BookingNotice bookingNotice = new BookingNotice();
        bookingNotice.setCarrier(new Carrier());
        bookingNotice.setFirstMainCarriage(new FirstMainCarriage());
        bookingNotice.setLastMainCarriage(new LastMainCarriage());
        bookingNotice.setReferences(asList(
                new Reference(ReferenceType.CarrierContractNumber.getCode(), contractNumber),
                new Reference(ReferenceType.FFReferenceNumber.getCode(), "ffRef")
        ));

        bookingNotice.getCarrier().setScac(carrierScac);
        bookingNotice.getFirstMainCarriage().setEstimatedDepartureDateTimeUTC(departureDateTimeUtc);
        bookingNotice.getFirstMainCarriage().setPortOfLoadUNLoc(portOfLoadUnloc);
        bookingNotice.getLastMainCarriage().setPortOfDischargeUNLoc(portOfDischargeUnloc);
        return bookingNotice;
    }


    private void initGeographyClientMock() {
        given(geographyClientMock.getByUnlocCode(PORT_OF_LOAD_UNLOC))
                .willReturn(Optional.of(Geography.builder().locationId(PORT_OF_LOAD_ID).build()));
        given(geographyClientMock.getByUnlocCode(PORT_OF_DISCHARGE_UNLOC))
                .willReturn(Optional.of(Geography.builder().locationId(PORT_OF_DISCHARGE_ID).build()));
    }

    private void initNetworkParticipantClientMock() {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(MAERSK_PARTICIPANT_ID);

        given(networkParticipantServiceClientMock.findNetworkParticipantByScac(MAERSK_SCAC))
                .willReturn(Optional.of(networkParticipant));
    }

    private void initCarrierServiceClientMock() {
        CarrierService carrierService = new CarrierService();
        carrierService.setId(MAERSK_SERVICE_ID);
        given(carrierServiceClientMock.findServicesBy(MAERSK_PARTICIPANT_ID,
                PORT_OF_LOAD_ID, PORT_OF_DISCHARGE_ID))
                .willReturn(singletonList(carrierService));
    }
}
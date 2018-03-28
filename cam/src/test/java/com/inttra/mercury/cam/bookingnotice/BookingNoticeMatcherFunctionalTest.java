package com.inttra.mercury.cam.bookingnotice;

import com.fasterxml.jackson.core.type.TypeReference;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.TestUtil;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.persistence.AllocationDao;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeMatcher;
import com.inttra.mercury.cam.contract.model.Booking;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.ws.rs.core.MediaType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.matching;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.inttra.mercury.cam.CarrierServiceResourceStubs.MAERSK_PARTICIPANT_ID;
import static com.inttra.mercury.cam.CarrierServiceResourceStubs.MAERSK_SERVICE_ID;
import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.GLOBAL_PARTICIPANT_ID;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


public class BookingNoticeMatcherFunctionalTest extends BookingNoticeTestFixture {

    private InttraPrincipal inttraPrincipal = buildInttraPrincipal();
    private ArgumentCaptor<Forecast> forecastCaptor = ArgumentCaptor.forClass(Forecast.class);
    private ArgumentCaptor<Allocation> allocationCaptor = ArgumentCaptor.forClass(Allocation.class);
    private ArgumentCaptor<List<Contract>> contractCaptor = ArgumentCaptor.forClass(List.class);
    private ArgumentCaptor<BookingNotice> bookingNoticeCaptor = ArgumentCaptor.forClass(BookingNotice.class);

    private CustomerService customerService = injector.getInstance(CustomerService.class);
    private ForecastDao forecastDaoMock = injector.getInstance(ForecastDao.class);
    private AllocationDao allocationDaoMock = injector.getInstance(AllocationDao.class);
    private ContractDao contractDaoMock = injector.getInstance(ContractDao.class);
    private BookingNoticeDao bookingNoticeDaoMock = injector.getInstance(BookingNoticeDao.class);
    private BookingNoticeMatcher bookingNoticeMatcher = injector.getInstance(BookingNoticeMatcher.class);
    private WireMockServer networkServicesServer = injector.getInstance(WireMockServer.class);


    private List<BookingNotice> buildBookingNotices(String fileName) {
        String request = readFile(fileName, getClass());
        return fromJson(request, new TypeReference<List<BookingNotice>>() {
        });
    }

    private InttraPrincipal buildInttraPrincipal() {
        InttraPrincipal inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setCompanyId(834286);
        inttraPrincipal.setNetworkParticipantId(GLOBAL_PARTICIPANT_ID);
        return inttraPrincipal;
    }

    private void setupNetworkParticipants() {
        customerService.addCustomer(Customer.builder()
                .customerKey("216")
                .globalManagingParticipantId(GLOBAL_PARTICIPANT_ID)
                .name("RWMC")
                .alias("RWMC")
                .address(Address.builder().build())
                .build());
    }

    private void buildForecast() {
        String forecastJson = TestUtil.readFile("functional/forecast.json", getClass());
        List<Forecast> forecastList = new ArrayList<>();
        Forecast forecast = TestUtil.fromJson(forecastJson, Forecast.class);
        forecastList.add(forecast);
        given(forecastDaoMock.findOne("660eac2a-7bc2-4a36-805b-c6cd30bb1d04")).willReturn(Optional.of(forecast));
        given(forecastDaoMock.findAllocatedForecasts(GLOBAL_PARTICIPANT_ID, new YearAndWeek(2017, 48), new YearAndWeek(2017, 48))).willReturn(forecastList);

        Allocation allocation = forecast.getAllocations().get(0);
        allocation.setGlobalParticipantId(GLOBAL_PARTICIPANT_ID);
        given(allocationDaoMock.findOne("660eac2a-7bc2-4a36-805b-c6cd30bb1d04", "A_3f88ee51-ce7a-495d-9eea-182c015b3fcd"))
            .willReturn(Optional.of(forecast.getAllocations().get(0)));
    }

    private void buildContract() {
        String contractJson = TestUtil.readFile("functional/contract.json", getClass());
        Contract contract = TestUtil.fromJson(contractJson, Contract.class);
        given(contractDaoMock.findByIds(any())).willReturn(asList(contract));
    }

    @Before
    public void init() throws Exception {
        networkServicesServer.addStubMapping(get(urlPathEqualTo("/network/carrier/service/222/ports"))
                .withQueryParam("polByTradeLane", matching(".*"))
                .willReturn(aResponse()
                        .withBody("[]")
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build());
        setupNetworkParticipants();
        buildForecast();
        supplyDao.save(fromJson(readFile("functional/supply.json", getClass()), Supply.class));
    }

    @Test
    public void shouldMatch_ExtRequest() {
        //given
        List<BookingNotice> bks = buildBookingNotices("functional/external_request.json");

        //when
        bookingNoticeMatcher.match(inttraPrincipal, bks);

        //then
        verifyUpdateToBookingNotice();
        verify(contractDaoMock, never()).saveAll(contractCaptor.capture());
        verify(allocationDaoMock, times(1)).updateBookingFields(allocationCaptor.capture());
    }

    @Test
    public void shouldMatch_ExtConfirm_InStore_ExtRequest() throws Exception {
        //given
        List<BookingNotice> confirms = buildBookingNotices("functional/external_confirm.json");
        List<BookingNotice> bksInStore = buildBookingNotices("functional/external_request.json");
        bksInStore.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        given(bookingNoticeDaoMock.getBookingNoticesByFreightForwarderRef(any())).willReturn(bksInStore);
        buildContract();

        //when
        bookingNoticeMatcher.match(inttraPrincipal, confirms);

        //then
        verify(bookingNoticeDaoMock, never()).save(bookingNoticeCaptor.capture());
        verifyUpdateToAllocation("C701031169", null, 50, 1);
        verifyUpdateToContract("C701031169", null, 50);
    }

    @Test
    public void shouldMatch_ExtDecline_InStore_ExtRequest() throws Exception {
        //given
        List<BookingNotice> declines = buildBookingNotices("functional/external_decline.json");
        List<BookingNotice> bksInStore = buildBookingNotices("functional/external_request.json");
        bksInStore.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        given(bookingNoticeDaoMock.getBookingNoticesByFreightForwarderRef(any())).willReturn(bksInStore);
        buildContract();

        //when
        bookingNoticeMatcher.match(inttraPrincipal, declines);

        //then
        verifyUpdateToAllocation(null, null, 0, 1);
        verify(bookingNoticeDaoMock, times(1)).save(bookingNoticeCaptor.capture());
        verify(contractDaoMock, times(1)).saveAll(contractCaptor.capture());
        assertThat(contractCaptor.getValue().get(0).getBookings()).isEmpty();
    }

    @Test
    public void shouldMatch_ExtRequestConfirm() throws Exception {
        //given
        List<BookingNotice> bks = buildBookingNotices("functional/external_request.json");
        List<BookingNotice> bks1 = buildBookingNotices("functional/external_confirm.json");
        bks.add(bks1.get(0));
        buildContract();

        //when
        bookingNoticeMatcher.match(inttraPrincipal, bks);

        //then
        verifyUpdateToAllocation("C701031169", null, 50, 2);
        verifyUpdateToBookingNotice();
        verifyUpdateToContract("C701031169", null, 50);
    }

    @Test
    public void shouldMatch_ExtRequestConfirmDecline() throws Exception {
        //given
        List<BookingNotice> bks = buildBookingNotices("functional/external_cancel.json");
        List<BookingNotice> bks1 = buildBookingNotices("functional/external_request.json");
        List<BookingNotice> bks2 = buildBookingNotices("functional/external_confirm.json");
        bks.add(bks1.get(0));
        bks.add(bks2.get(0));
        buildContract();

        //when
        bookingNoticeMatcher.match(inttraPrincipal, bks);

        //then
        verifyUpdateToAllocation(null, null, 0, 2);
        verify(bookingNoticeDaoMock, times(2)).save(bookingNoticeCaptor.capture());
        assertThat(bookingNoticeCaptor.getValue().isMatched()).isTrue();
        assertThat(bookingNoticeCaptor.getValue().getAllocationId()).isNull();
        verify(contractDaoMock, times(1)).saveAll(contractCaptor.capture());
        assertThat(contractCaptor.getValue().get(0).getBookings()).isEmpty();
    }

    @Test
    public void shouldMatch_InttraConfirmWithFFRef_InStore_ExtRequestConfirm() throws Exception {
        //given
        List<BookingNotice> confirms = buildBookingNotices("functional/inttra_confirm_with_ffref.json");
        List<BookingNotice> bksInStore = buildBookingNotices("functional/external_request.json");
        bksInStore.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        List<BookingNotice> bks1 = buildBookingNotices("functional/external_confirm.json");
        bksInStore.add(bks1.get(0));
        given(bookingNoticeDaoMock.getBookingNoticesByFreightForwarderRef(any())).willReturn(bksInStore);
        buildContract();

        //when
        bookingNoticeMatcher.match(inttraPrincipal, confirms);

        //then
        verifyUpdateToAllocation("C701031169", "INTTRA_REF", 65, 1);
        verify(bookingNoticeDaoMock, never()).save(bookingNoticeCaptor.capture());
        verifyUpdateToContract("C701031169", "INTTRA_REF", 65);
    }

    @Test //CBN Match
    public void shouldMatch_InttraConfirmWithoutFFRef_InStore_ExtRequestConfirm() throws Exception {
        //given
        List<BookingNotice> confirms = buildBookingNotices("functional/inttra_confirm_without_ffref.json");
        List<BookingNotice> bksInStore = buildBookingNotices("functional/external_request.json");
        bksInStore.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        List<BookingNotice> bks1 = buildBookingNotices("functional/external_confirm.json");
        bksInStore.add(bks1.get(0));
        given(bookingNoticeDaoMock.getBookingNoticesByFreightForwarderRef(any())).willReturn(bksInStore);
        given(bookingNoticeDaoMock.getBookingNoticesByCarrierBookingNumber(any())).willReturn(bksInStore);
        buildContract();

        //when
        bookingNoticeMatcher.match(inttraPrincipal, confirms);

        //then
        verifyUpdateToAllocation("C701031169", "INTTRA_REF", 65, 1);
        verify(bookingNoticeDaoMock, never()).save(bookingNoticeCaptor.capture());
        verifyUpdateToContract("C701031169", "INTTRA_REF", 65);
    }

    @Test
    public void shouldMatch_ExtRequest_InStore_InttraConfirmWithFFRef() throws Exception {
        //given
        List<BookingNotice> bks = buildBookingNotices("functional/external_request.json");
        List<BookingNotice> bksInStore = buildBookingNotices("functional/inttra_confirm_with_ffref.json");
        given(bookingNoticeDaoMock.getBookingNoticesByFreightForwarderRef(any())).willReturn(bksInStore);
        buildContract();

        //when
        bookingNoticeMatcher.match(inttraPrincipal, bks);

        //then
        verifyUpdateToAllocation("C701031169", "INTTRA_REF", 65, 2);
        verify(bookingNoticeDaoMock).save(bookingNoticeCaptor.capture());
        verifyUpdateToContract("C701031169", "INTTRA_REF", 65);
    }


    @Test
    public void shouldMatch_ExtRequestConfirm_InStore_InttraConfirmWithoutFFRef() throws Exception {
        //given
        List<BookingNotice> bksInStore = buildBookingNotices("functional/inttra_confirm_without_ffref.json");
        List<BookingNotice> bks = buildBookingNotices("functional/external_request.json");
        List<BookingNotice> bks1 = buildBookingNotices("functional/external_confirm.json");
        bks.add(bks1.get(0));
        given(bookingNoticeDaoMock.getBookingNoticesByFreightForwarderRef(any())).willReturn(bksInStore);
        buildContract();

        //when
        bookingNoticeMatcher.match(inttraPrincipal, bks);

        //then
        verifyUpdateToBookingNotice();
        verifyUpdateToAllocation("C701031169", "INTTRA_REF", 65, 2);
        verifyUpdateToContract("C701031169", "INTTRA_REF", 65);
    }

    @Test
    public void shouldNotMatch_ExtRequest() throws Exception {
        //given
        List<BookingNotice> bks = buildBookingNotices("functional/external_request.json");
        DateTimeFormatter DATEFORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate ld = LocalDate.parse("2017-12-30", DATEFORMATTER);
        bks.get(0).getFirstMainCarriage().setEstimatedDepartureDateTimeUTC(LocalDateTime.of(ld, LocalDateTime.now().toLocalTime()));

        //when
        bookingNoticeMatcher.match(inttraPrincipal, bks);

        //then
        verify(bookingNoticeDaoMock, never()).save(bookingNoticeCaptor.capture());
        verify(forecastDaoMock, never()).save(forecastCaptor.capture());
        verify(contractDaoMock, never()).saveAll(contractCaptor.capture());
    }

    @Test
    public void shouldNotMatch_ExtConfirm() throws Exception {
        //given
        List<BookingNotice> confirms = buildBookingNotices("functional/external_confirm_diff_ffref.json");
        List<BookingNotice> bksInStore = buildBookingNotices("functional/external_request.json");
        bksInStore.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        given(bookingNoticeDaoMock.getBookingNoticesByFreightForwarderRef("C701031169")).willReturn(bksInStore);
        buildContract();

        //when
        bookingNoticeMatcher.match(inttraPrincipal, confirms);

        //then
        verify(bookingNoticeDaoMock, never()).save(bookingNoticeCaptor.capture());
        verify(forecastDaoMock, never()).save(forecastCaptor.capture());
        verify(contractDaoMock, never()).saveAll(contractCaptor.capture());
    }

    @Test
    public void shouldMatchRequestBookingNoticeToSupply() {
        //given
        String supplyId = storeMaerskSupply(201748, "SomeContractNumber123", 50)
                .getUniqueId();

        BookingNotice bookingNotice = fromJson(readFile("functional/booking_notice_matching_supply.json", getClass()), BookingNotice.class);

        //when
        bookingNoticeMatcher.match(inttraPrincipal, singletonList(bookingNotice));

        //then
        verify(bookingNoticeDaoMock).save(bookingNoticeCaptor.capture());

        Optional<Supply> actualSupplyOptional = supplyDao.findOne(supplyId);
        assertThat(actualSupplyOptional).isPresent();

        BookingNotice savedBookingNotice = bookingNoticeCaptor.getValue();
        Supply savedSupply = actualSupplyOptional.get();

        assertThat(savedBookingNotice.getSupplyId()).isNotNull();
        assertThat(savedBookingNotice.isMatched()).isEqualTo(true);

        assertThat(savedSupply.getBookings()).hasSize(1);
        assertThat(savedSupply.getBookings().get(0).getInttraReferenceNumber()).isEqualTo("INTTRA_REF_123");
        assertThat(savedSupply.getBookings().get(0).getFFReferenceNumber()).isEqualTo("C701031169");
        assertThat(savedSupply.getBookings().get(0).getBookedTeu()).isEqualTo(50);

        assertThat(savedSupply.getUniqueId()).isEqualTo(bookingNotice.getSupplyId());
    }

    @Test
    public void shouldMatch_BatchofBookingNotices() {
        //given
        List<BookingNotice> confirms = buildBookingNotices("functional/batch/external_batch.json");
        //Booking 1
        given(bookingNoticeDaoMock.getBookingNoticesByFreightForwarderRef("FFREF1")).willReturn(new ArrayList<>());

        //Booking 2
        List<BookingNotice> bksInStore_1 = buildBookingNotices("functional/batch/external_request_1.json");
        bksInStore_1.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        given(bookingNoticeDaoMock.getBookingNoticesByFreightForwarderRef("FFREF2")).willReturn(bksInStore_1);

        //Booking 3
        List<BookingNotice> bksInStore_2 = buildBookingNotices("functional/batch/external_request_2.json");
        bksInStore_2.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        List<BookingNotice> bks1 = buildBookingNotices("functional/batch/inttra_confirm_1.json");
        bksInStore_2.add(bks1.get(0));
        given(bookingNoticeDaoMock.getBookingNoticesByFreightForwarderRef("FFREF3")).willReturn(bksInStore_2);

        //Booking 4
        given(bookingNoticeDaoMock.getBookingNoticesByFreightForwarderRef("FFREF5")).willReturn(new ArrayList<>());

        //Booking 5
        List<BookingNotice> bksInStore_3 = buildBookingNotices("functional/batch/external_request_3.json");
        bksInStore_3.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        List<BookingNotice> bks3 = buildBookingNotices("functional/batch/inttra_confirm_2.json");
        bksInStore_3.add(bks3.get(0));
        given(bookingNoticeDaoMock.getBookingNoticesByFreightForwarderRef("FFREF4")).willReturn(bksInStore_3);

        buildContract();

        //when
        bookingNoticeMatcher.match(inttraPrincipal, confirms);

        //then
        verify(allocationDaoMock, times(4)).updateBookingFields(allocationCaptor.capture());
        verify(contractDaoMock, times(3)).saveAll(contractCaptor.capture());
        verify(bookingNoticeDaoMock, times(2)).save(bookingNoticeCaptor.capture());
    }

    private void verifyUpdateToAllocation(String ffRef, String inttraRef, double bookedTeu, int times) {
        verify(allocationDaoMock, times(times)).updateBookingFields(allocationCaptor.capture());
        Allocation a = allocationCaptor.getValue();
        assertThat(a.getFFReferenceNumber()).isEqualTo(ffRef);
        assertThat(a.getInttraReferenceNumber()).isEqualTo(inttraRef);
        assertThat(a.getBookedTeu()).isEqualTo(bookedTeu);
    }

    private void verifyUpdateToContract(String ffRef, String inttraRef, double bookedTeu) {
        verify(contractDaoMock, times(1)).saveAll(contractCaptor.capture());
        Booking booking = contractCaptor.getValue().get(0).getBookings().get(0);
        System.out.println(booking);
        assertThat(booking.getFFReferenceNumber()).isEqualTo(ffRef);
        assertThat(booking.getInttraReferenceNumber()).isEqualTo(inttraRef);
        assertThat(booking.getBookedTeu()).isEqualTo(bookedTeu);
    }

    private void verifyUpdateToBookingNotice() {
        verify(bookingNoticeDaoMock, times(1)).save(bookingNoticeCaptor.capture());
        assertThat(bookingNoticeCaptor.getValue().isMatched()).isTrue();
        assertThat(bookingNoticeCaptor.getValue().getAllocationId()).isEqualTo("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
    }


    private Supply storeMaerskSupply(int yearAndWeek, String contractNumber, int teuQuantity) {
        Supply supply = new Supply();
        SupplyDetails supplyDetails = SupplyDetails.builder()
                .supplyBy(SupplyBy.PORT)
                .contractNumber(contractNumber)
                .serviceId(MAERSK_SERVICE_ID)
                .carrierParticipantId(MAERSK_PARTICIPANT_ID)
                .build();

        supply.setGlobalParticipantId(GLOBAL_PARTICIPANT_ID);
        supply.setYearAndWeek(yearAndWeek);
        supply.setDetails(supplyDetails);
        supply.setTeuQuantity(teuQuantity);
        return supplyDao.save(supply);
    }
}
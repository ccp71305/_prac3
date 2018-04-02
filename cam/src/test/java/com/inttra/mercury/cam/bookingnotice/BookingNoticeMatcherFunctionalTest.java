package com.inttra.mercury.cam.bookingnotice;

import com.fasterxml.jackson.core.type.TypeReference;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.resources.BookingNoticeResource;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeMatcher;
import com.inttra.mercury.cam.contract.model.Booking;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.SocketUtils;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.redshift.model.BookingState;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.core.MediaType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
import static com.inttra.mercury.cam.customassert.AllocationAssert.assertAllocation;
import static com.inttra.mercury.cam.customassert.BookingNoticeAssert.assertBookingNotice;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;


public class BookingNoticeMatcherFunctionalTest extends TestDataContext {

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(BookingNoticeResource.class))
            .build();

    private InttraPrincipal inttraPrincipal = buildInttraPrincipal();

    private CustomerService customerService = injector.getInstance(CustomerService.class);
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

    private void storeForecastWithAllocations() {
        forecastDao.save(fromJson(readFile("functional/forecast.json", getClass()), Forecast.class));
        List<Allocation> allocations = fromJson(readFile("functional/forecast_allocations.json", getClass()), new TypeReference<List<Allocation>>() {
        });
        allocations.forEach(allocation -> allocationDao.save(allocation));
    }

    @Before
    public void init() {
        networkServicesServer.addStubMapping(get(urlPathEqualTo("/network/carrier/service/222/ports"))
                .withQueryParam("polByTradeLane", matching(".*"))
                .willReturn(aResponse()
                        .withBody("[]")
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON)).build());
        setupNetworkParticipants();
        storeForecastWithAllocations();
        supplyDao.save(fromJson(readFile("functional/supply.json", getClass()), Supply.class));
    }

    @Test
    public void shouldMatch_ExtRequest() {
        //given
        List<BookingNotice> bks = buildBookingNotices("functional/external_request.json");

        //when
        bookingNoticeMatcher.match(inttraPrincipal, bks);

        //then
        List<Allocation> allocations = allocationDao.findAllocations(GLOBAL_PARTICIPANT_ID, YearAndWeek.valueOf(201748), YearAndWeek.valueOf(201748));

        assertThat(allocations).hasSize(1);
        assertAllocation(allocations.get(0))
                .hasFFReferenceNumber("C701031169")
                .hasNoInttraReferenceNumber()
                .hasZeroBookedTeu();

        List<BookingNotice> bookingNotices = bookingNoticeDao.findAll();

        assertThat(bookingNotices).hasSize(1);
        assertThat(bookingNotices.get(0).isMatched()).isTrue();
        assertThat(bookingNotices.get(0).getAllocationId())
                .isEqualTo("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
    }

    @Test
    public void shouldMatch_ExtConfirm_InStore_ExtRequest() {
        //given
        List<BookingNotice> confirms = buildBookingNotices("functional/external_confirm.json");
        List<BookingNotice> bksInStore = buildBookingNotices("functional/external_request.json");
        bksInStore.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        bookingNoticeDao.saveAll(bksInStore);
        contractDao.save(fromJson(readFile("functional/contract.json", getClass()), Contract.class));

        //when
        bookingNoticeMatcher.match(inttraPrincipal, confirms);

        //then
        List<Allocation> allocations = allocationDao.findAllocations(GLOBAL_PARTICIPANT_ID, YearAndWeek.valueOf(201748), YearAndWeek.valueOf(201748));
        assertThat(allocations).hasSize(1);

        assertAllocation(allocations.get(0))
                .hasFFReferenceNumber("C701031169")
                .hasNoInttraReferenceNumber()
                .hasBookedTeu(50);

        verifyUpdateToContract("C701031169", null, 50);
    }

    @Test
    public void shouldMatch_ExtDecline_InStore_ExtRequest() {
        //given
        List<BookingNotice> declines = buildBookingNotices("functional/external_decline.json");
        List<BookingNotice> bksInStore = buildBookingNotices("functional/external_request.json");
        bksInStore.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        bookingNoticeDao.saveAll(bksInStore);
        contractDao.save(fromJson(readFile("functional/contract.json", getClass()), Contract.class));

        //when
        bookingNoticeMatcher.match(inttraPrincipal, declines);

        //then
        List<Allocation> allocations = allocationDao.findAllocations(GLOBAL_PARTICIPANT_ID, YearAndWeek.valueOf(201748), YearAndWeek.valueOf(201748));
        assertThat(allocations).hasSize(1);

        assertAllocation(allocations.get(0))
                .hasNoFFReferenceNumber()
                .hasNoInttraReferenceNumber()
                .hasZeroBookedTeu();

        List<Contract> contracts = contractDao.findByGlobalParticipantId(GLOBAL_PARTICIPANT_ID);
        assertThat(contracts).hasSize(1);
        assertThat(contracts.get(0).getBookings()).isEmpty();
    }

    @Test
    public void shouldMatch_ExtRequestConfirm() {
        //given
        List<BookingNotice> bks = buildBookingNotices("functional/external_request.json");
        List<BookingNotice> bks1 = buildBookingNotices("functional/external_confirm.json");
        bks.add(bks1.get(0));
        contractDao.save(fromJson(readFile("functional/contract.json", getClass()), Contract.class));

        //when
        bookingNoticeMatcher.match(inttraPrincipal, bks);

        //then
        List<Allocation> allocations = allocationDao.findAllocations(GLOBAL_PARTICIPANT_ID, YearAndWeek.valueOf(201748), YearAndWeek.valueOf(201748));
        assertThat(allocations).hasSize(1);

        assertAllocation(allocations.get(0))
                .hasFFReferenceNumber("C701031169")
                .hasNoInttraReferenceNumber()
                .hasBookedTeu(50);

        List<BookingNotice> bookingNotices = bookingNoticeDao.findAll();
        assertThat(bookingNotices).hasSize(1);
        assertBookingNotice(bookingNotices.get(0))
                .isMatched()
                .hasAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");

        verifyUpdateToContract("C701031169", null, 50);
    }

    @Test
    public void shouldMatch_ExtRequestConfirmDecline() {
        //given
        List<BookingNotice> bks = buildBookingNotices("functional/external_cancel.json");
        List<BookingNotice> bks1 = buildBookingNotices("functional/external_request.json");
        List<BookingNotice> bks2 = buildBookingNotices("functional/external_confirm.json");
        bks.add(bks1.get(0));
        bks.add(bks2.get(0));
        contractDao.save(fromJson(readFile("functional/contract.json", getClass()), Contract.class));

        //when
        bookingNoticeMatcher.match(inttraPrincipal, bks);

        //then
        List<Allocation> allocations = allocationDao.findAllocations(GLOBAL_PARTICIPANT_ID, YearAndWeek.valueOf(201748), YearAndWeek.valueOf(201748));
        assertThat(allocations).hasSize(1);

        assertAllocation(allocations.get(0))
                .hasNoFFReferenceNumber()
                .hasNoInttraReferenceNumber()
                .hasZeroBookedTeu();

        List<BookingNotice> bookingNotices = bookingNoticeDao.findAll();
        assertThat(bookingNotices).hasSize(1);

        assertBookingNotice(bookingNotices.get(0))
                .isMatched()
                .hasNoAllocationId();

        List<Contract> contracts = contractDao.findByGlobalParticipantId(GLOBAL_PARTICIPANT_ID);
        assertThat(contracts).hasSize(1);
        assertThat(contracts.get(0).getBookings()).isEmpty();
    }

    @Test
    public void shouldMatch_InttraConfirmWithFFRef_InStore_ExtRequestConfirm() {
        //given
        List<BookingNotice> confirms = buildBookingNotices("functional/inttra_confirm_with_ffref.json");
        List<BookingNotice> bksInStore = buildBookingNotices("functional/external_request.json");
        bksInStore.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        List<BookingNotice> bks1 = buildBookingNotices("functional/external_confirm.json");
        bksInStore.add(bks1.get(0));
        bookingNoticeDao.saveAll(bksInStore);
        contractDao.save(fromJson(readFile("functional/contract.json", getClass()), Contract.class));

        //when
        bookingNoticeMatcher.match(inttraPrincipal, confirms);

        //then
        List<Allocation> allocations = allocationDao.findAllocations(GLOBAL_PARTICIPANT_ID, YearAndWeek.valueOf(201748), YearAndWeek.valueOf(201748));
        assertThat(allocations).hasSize(1);

        assertAllocation(allocations.get(0))
                .hasFFReferenceNumber("C701031169")
                .hasInttraReferenceNumber("INTTRA_REF")
                .hasBookedTeu(65);

        verifyUpdateToContract("C701031169", "INTTRA_REF", 65);
    }

    @Test //CBN Match
    public void shouldMatch_InttraConfirmWithoutFFRef_InStore_ExtRequestConfirm() {
        //given
        List<BookingNotice> confirms = buildBookingNotices("functional/inttra_confirm_without_ffref.json");
        List<BookingNotice> bksInStore = buildBookingNotices("functional/external_request.json");
        bksInStore.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        List<BookingNotice> bks1 = buildBookingNotices("functional/external_confirm.json");
        bksInStore.add(bks1.get(0));
        bookingNoticeDao.saveAll(bksInStore);
        contractDao.save(fromJson(readFile("functional/contract.json", getClass()), Contract.class));

        //when
        bookingNoticeMatcher.match(inttraPrincipal, confirms);

        //then
        List<Allocation> allocations = allocationDao.findAllocations(GLOBAL_PARTICIPANT_ID, YearAndWeek.valueOf(201748), YearAndWeek.valueOf(201748));
        assertThat(allocations).hasSize(1);

        assertAllocation(allocations.get(0))
                .hasFFReferenceNumber("C701031169")
                .hasInttraReferenceNumber("INTTRA_REF")
                .hasBookedTeu(65);

        verifyUpdateToContract("C701031169", "INTTRA_REF", 65);
    }

    @Test
    public void shouldMatch_ExtRequest_InStore_InttraConfirmWithFFRef() {
        //given
        List<BookingNotice> bks = buildBookingNotices("functional/external_request.json");
        List<BookingNotice> bksInStore = buildBookingNotices("functional/inttra_confirm_with_ffref.json");
        bookingNoticeDao.saveAll(bksInStore);
        contractDao.save(fromJson(readFile("functional/contract.json", getClass()), Contract.class));

        //when
        bookingNoticeMatcher.match(inttraPrincipal, bks);

        //then
        List<Allocation> allocations = allocationDao.findAllocations(GLOBAL_PARTICIPANT_ID, YearAndWeek.valueOf(201748), YearAndWeek.valueOf(201748));
        assertThat(allocations).hasSize(1);

        assertAllocation(allocations.get(0))
                .hasFFReferenceNumber("C701031169")
                .hasInttraReferenceNumber("INTTRA_REF")
                .hasBookedTeu(65);

        verifyUpdateToContract("C701031169", "INTTRA_REF", 65);
    }


    @Test
    @Ignore
    public void shouldMatch_ExtRequestConfirm_InStore_InttraConfirmWithoutFFRef() {
        //given
        List<BookingNotice> bksInStore = buildBookingNotices("functional/inttra_confirm_without_ffref.json");
        List<BookingNotice> bks = buildBookingNotices("functional/external_request.json");
        List<BookingNotice> bks1 = buildBookingNotices("functional/external_confirm.json");
        bks.add(bks1.get(0));
        bookingNoticeDao.saveAll(bksInStore);
        contractDao.save(fromJson(readFile("functional/contract.json", getClass()), Contract.class));

        //when
        bookingNoticeMatcher.match(inttraPrincipal, bks);

        //then
        List<BookingNotice> bookingNotices = bookingNoticeDao.findAll();
        Optional<BookingNotice> requestBookingNotice = bookingNotices.stream()
                .filter(bookingNotice -> BookingState.REQUEST.getCode().equals(bookingNotice.getState())).findAny();

        assertBookingNotice(requestBookingNotice.get())
                .isMatched()
                .hasAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");

        List<Allocation> allocations = allocationDao.findAllocations(GLOBAL_PARTICIPANT_ID, YearAndWeek.valueOf(201748), YearAndWeek.valueOf(201748));
        assertThat(allocations).hasSize(1);

        assertAllocation(allocations.get(0))
                .hasFFReferenceNumber("C701031169")
                .hasInttraReferenceNumber("INTTRA_REF")
                .hasBookedTeu(65);

        verifyUpdateToContract("C701031169", "INTTRA_REF", 65);
    }

    @Test
    public void shouldNotMatch_ExtRequest() {
        //given
        List<BookingNotice> bks = buildBookingNotices("functional/external_request.json");
        DateTimeFormatter DATEFORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate ld = LocalDate.parse("2017-12-30", DATEFORMATTER);
        bks.get(0).getFirstMainCarriage().setEstimatedDepartureDateTimeUTC(LocalDateTime.of(ld, LocalDateTime.now().toLocalTime()));

        //when
        bookingNoticeMatcher.match(inttraPrincipal, bks);

        //then
        List<Allocation> allocations = allocationDao.findAllocations(GLOBAL_PARTICIPANT_ID, YearAndWeek.valueOf(201748), YearAndWeek.valueOf(201748));
        assertThat(allocations).hasSize(1);

        assertAllocation(allocations.get(0))
                .hasNoFFReferenceNumber()
                .hasNoInttraReferenceNumber()
                .hasZeroBookedTeu();
    }

    @Test
    public void shouldNotMatch_ExtConfirm() {
        //given
        List<BookingNotice> confirms = buildBookingNotices("functional/external_confirm_diff_ffref.json");
        List<BookingNotice> bksInStore = buildBookingNotices("functional/external_request.json");
        bksInStore.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        bookingNoticeDao.saveAll(bksInStore);
        contractDao.save(fromJson(readFile("functional/contract.json", getClass()), Contract.class));

        //when
        bookingNoticeMatcher.match(inttraPrincipal, confirms);

        //then
        Optional<Forecast> savedForecastOptional = forecastDao.findOne("660eac2a-7bc2-4a36-805b-c6cd30bb1d04");

        assertThat(savedForecastOptional).isPresent();

        List<Allocation> allocations = allocationDao.findAllocations(GLOBAL_PARTICIPANT_ID, YearAndWeek.valueOf(201748), YearAndWeek.valueOf(201748));
        assertThat(allocations).hasSize(1);

        assertAllocation(allocations.get(0))
                .hasNoFFReferenceNumber()
                .hasNoInttraReferenceNumber()
                .hasZeroBookedTeu();
    }

    @Test
    public void shouldMatchRequestBookingNoticeToSupply() {
        //given
        Contract contract = fromJson(readFile("functional/contract.json", getClass()), Contract.class);
        contract.setContractNumber("NUMBERONLY");
        contract.setUniqueId(contract.constructPrimaryKey());
        contractDao.save(contract);
        String supplyId = storeMaerskSupply(201748, contract.getUniqueId(), contract.getContractNumber(), 50)
                .getUniqueId();

        BookingNotice bookingNoticeRequest = fromJson(readFile("functional/booking_notice_matching_supply.json", getClass()), BookingNotice.class);
        BookingNotice bookingNoticeConfirm = fromJson(readFile("functional/booking_notice_supply_confirm.json", getClass()), BookingNotice.class);
        bookingNoticeDao.saveAll(asList(bookingNoticeConfirm, bookingNoticeRequest));

        //when
        bookingNoticeMatcher.match(inttraPrincipal, asList(bookingNoticeRequest, bookingNoticeConfirm));

        //then
        Optional<Supply> actualSupplyOptional = supplyDao.findOne(supplyId);
        assertThat(actualSupplyOptional).isPresent();

        List<BookingNotice> bookingNotices = bookingNoticeDao.findAll();
        assertThat(bookingNotices).hasSize(2);

        Optional<BookingNotice> requestBookingNotice = bookingNotices.stream()
                .filter(bn -> bn.getState().equals(BookingState.REQUEST.getCode()))
                .findFirst();
        assertThat(requestBookingNotice).isPresent();
        assertBookingNotice(requestBookingNotice.get())
                .isMatched()
                .hasSupplyId(supplyId);

        Supply savedSupply = actualSupplyOptional.get();

        assertThat(savedSupply.getBookings()).hasSize(1);
        assertThat(savedSupply.getBookings().get(0).getFFReferenceNumber()).isEqualTo("C701031169");
        assertThat(savedSupply.getBookings().get(0).getBookedTeu()).isEqualTo(50); //teu

        assertThat(savedSupply.getUniqueId()).isEqualTo(bookingNoticeRequest.getSupplyId());
    }

    @Test
    public void shouldMatch_BatchofBookingNotices() {
        //given
        List<BookingNotice> confirms = buildBookingNotices("functional/batch/external_batch.json");
        //Booking 1

        //Booking 2
        List<BookingNotice> bksInStore_1 = buildBookingNotices("functional/batch/external_request_1.json");
        bksInStore_1.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        bookingNoticeDao.saveAll(bksInStore_1);

        //Booking 3
        List<BookingNotice> bksInStore_2 = buildBookingNotices("functional/batch/external_request_2.json");
        bksInStore_2.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        List<BookingNotice> bks1 = buildBookingNotices("functional/batch/inttra_confirm_1.json");
        bksInStore_2.add(bks1.get(0));
        bookingNoticeDao.saveAll(bksInStore_2);

        //Booking 4

        //Booking 5
        List<BookingNotice> bksInStore_3 = buildBookingNotices("functional/batch/external_request_3.json");
        bksInStore_3.get(0).setAllocationId("660eac2a-7bc2-4a36-805b-c6cd30bb1d04|96decaee-316f-4ea8-bf70-ca99290b0d72");
        List<BookingNotice> bks3 = buildBookingNotices("functional/batch/inttra_confirm_2.json");
        bksInStore_3.add(bks3.get(0));
        bookingNoticeDao.saveAll(bksInStore_3);

        contractDao.save(fromJson(readFile("functional/contract.json", getClass()), Contract.class));

        //when
        bookingNoticeMatcher.match(inttraPrincipal, confirms);

        //then
        List<Allocation> allocations = allocationDao.findAllocations(GLOBAL_PARTICIPANT_ID, YearAndWeek.valueOf(201748), YearAndWeek.valueOf(201748));
        assertThat(allocations).hasSize(1);

        assertAllocation(allocations.get(0))
                .hasFFReferenceNumber("FFREF2")
                .hasInttraReferenceNumber("INTTRA_REF")
                .hasBookedTeu(65);
    }

    private void verifyUpdateToContract(String ffRef, String inttraRef, double bookedTeu) {
        List<Contract> contracts = contractDao.findByGlobalParticipantId(GLOBAL_PARTICIPANT_ID);

        assertThat(contracts).hasSize(1);
        assertThat(contracts.get(0).getBookings()).hasSize(1);

        Booking booking = contracts.get(0).getBookings().get(0);
        assertThat(booking.getFFReferenceNumber()).isEqualTo(ffRef);
        assertThat(booking.getInttraReferenceNumber()).isEqualTo(inttraRef);
        assertThat(booking.getBookedTeu()).isEqualTo(bookedTeu);
    }

    private Supply storeMaerskSupply(int yearAndWeek, String contractId, String contractNumber, int teuQuantity) {
        Supply supply = new Supply();
        SupplyDetails supplyDetails = SupplyDetails.builder()
                .supplyBy(SupplyBy.PORT)
                .contractId(contractId)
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
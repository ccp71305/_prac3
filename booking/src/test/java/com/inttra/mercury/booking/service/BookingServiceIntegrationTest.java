package com.inttra.mercury.booking.service;


import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.elasticsearch.IndexedBooking;
import com.inttra.mercury.booking.elasticsearch.IndexedLocation;
import com.inttra.mercury.booking.elasticsearch.Searcher;
import com.inttra.mercury.booking.exceptions.AuthorizationException;
import com.inttra.mercury.booking.exceptions.StateTransitionException;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.util.IdGenerator;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;
import io.searchbox.core.SearchResult;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static com.inttra.mercury.booking.model.Common.Artifacts.DangerousGoods.ERROR_996001;
import static org.assertj.core.api.Assertions.assertThat;


public class BookingServiceIntegrationTest extends AbstractIntegrationTest {

    private BookingService newBookingService() {
        return getInstance(BookingService.class);
    }

    private void verifyRequested(BookingService bs, InttraPrincipal booker, Contract contract, BookingResult res, Channel expectedChannel)
        throws Exception {

        Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);

        BookingLocator bookingLocator = bs.getBookingLocator();
        Booking booking = bookingLocator.findByBookingId(res.getBooking().getBookingId());

        Assert.assertNotNull(booking);
        Assert.assertNotNull(booking.getBookingId());
        Assert.assertNotNull(booking.getBookerId());
        Assert.assertEquals(booking.getBookerId(), "999999");
        Assert.assertNotNull(booking.getBookerName());
        Assert.assertNotNull(booking.getCarrierId());
        Assert.assertEquals(booking.getCarrierId(), "888999");
        Assert.assertNotNull(booking.getCarrierName());
        Assert.assertNotNull(booking.getBookerId());
        Assert.assertEquals(booking.getBookerId(), "999999");
        Assert.assertNotNull(booking.getBookerName());
        Assert.assertEquals(booking.calcState(), contract.getBookingStateValue());
        Assert.assertNotNull(booking.getExpiresOn());
        Assert.assertNotNull(booking.getChannel());
        Assert.assertEquals(booking.getChannel(), expectedChannel);
        Assert.assertNotNull(booking.calcCreatedBy());
        Assert.assertEquals(booking.calcCreatedBy(), booker.getName());
        Assert.assertNotNull(booking.calcCreatedByFullName());
        Assert.assertEquals(booking.calcCreatedByFullName(), booker.calcFullName());

        BookingDetailDao bookingDetailDao = bs.getBookingDetailDao();
        List<BookingDetail> details = bookingDetailDao.findByBookingId(booking.getBookingId());

        Assert.assertNotNull(details);
        Assert.assertTrue(details.size() == 1);

        BookingDetail detail = details.get(0);
        Assert.assertNotNull(detail.getBookingId());
        Assert.assertEquals(detail.getBookingId(), booking.getBookingId());
        Assert.assertNotNull(detail.getExpiresOn());
        Assert.assertEquals(detail.getExpiresOn(), booking.getExpiresOn());
        Assert.assertNotNull(detail.getAudit());
        Assert.assertNotNull(detail.getChannel());
        Assert.assertEquals(detail.getChannel(), expectedChannel);
    }

    @Test(groups = {"integration"})
    public void testRequestWebChannel() throws Exception {

    	User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult res = bookingService.request(booker, request, null);

        verifyRequested(bookingService, booker, request, res, Channel.WEB);

        Assert.assertNotNull(res.getBooking().getBookerId());
        Assert.assertEquals(res.getBooking().getBookerId(), request.getBookerId());
        Assert.assertNotNull(res.getBooking().getCarrierId());
        Assert.assertEquals(res.getBooking().getCarrierId(), request.getCarrierId());
    }

    @Test(groups = {"integration"})
    public void testRequestDGSAPIWIthBlankIMOCode() {

        User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request_with_dgs_additional_fields.json", BookingRequestContract.class);
        // modify the contract to for the test 
        request.setInttraReference(null);
        request.getPackageDetails().get(0).getDangerousGoods().get(0).setCode("");
        
        BookingService bookingService = newBookingService();
        request.setChannel(Channel.API);
        try {
            bookingService.request(booker, request, null);
        }catch(BookingValidationException bve){
            assertThat(bve.getMessage()).isEqualTo("Validation errors in request.");
            // ERROR_996001 = Primary IMO Class is required when hazmat details are provided for a cargo item.
            assertThat(bve.getErrors()).isNotEmpty().extracting(ValidationError::getCode).contains(ERROR_996001);
        }
    }

    @Test(groups = {"integration"})
    public void testRequestWebChannelWithBothPartyName() throws Exception {

        User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request_partyname.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult res = bookingService.request(booker, request, null);

        verifyRequested(bookingService, booker, request, res, Channel.WEB);

        Assert.assertNotNull(res.getBooking().getBookerId());
        Assert.assertEquals(res.getBooking().getBookerId(), request.getBookerId());
        Assert.assertNotNull(res.getBooking().getCarrierId());
        Assert.assertEquals(res.getBooking().getCarrierId(), request.getCarrierId());
    }

    @Test(groups = {"integration"})
    public void testRequestMaxFile() throws Exception {
        User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("requestlarge.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult res = bookingService.request(booker, request, null);

        verifyRequested(bookingService, booker, request, res, Channel.WEB);

        Assert.assertNotNull(res.getBooking());
    }

    @Test(groups = { "integration" })
    public void testRequestEdiChannel() throws Exception {

    	Client booker = TestSupport.genRandomClient(999999);

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.EDI);
        request.setShipmentId(TestSupport.genRandomString("Ship",25));
        BookingResult res = bookingService.request(booker, request, null);

        verifyRequested(bookingService, booker, request, res, Channel.EDI);

        Assert.assertNotNull(res.getBooking().getBookerId());
        Assert.assertEquals(res.getBooking().getBookerId(), request.getBookerId());
        Assert.assertNotNull(res.getBooking().getCarrierId());
        Assert.assertEquals(res.getBooking().getCarrierId(), request.getCarrierId());
    }

    @Test(groups = {"integration"})
    public void testFindBooking() throws Exception {

    	User booker = TestSupport.genRandomUser(999999);

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult bookingResult = bookingService.request(booker, request, null);
        verifyRequested(bookingService, booker, request, bookingResult, Channel.WEB);


        String inttraReference = bookingResult.getBooking().getInttraReferenceNumber();
        Booking booking = bookingService.getBooking(booker,inttraReference);

        Assert.assertNotNull(booking);
        // DynamoDB Enhanced Client @DynamoDbVersionAttribute sets version on the DB record
        // but does not mutate the in-memory object (unlike SDK v1 DynamoDBMapper).
        // Normalize version for equality comparison.
        bookingResult.getBooking().getDetails().forEach(d -> {
            if (d.getVersion() == null) d.setVersion(1);
        });
        // DynamoDB stores audit timestamps via AuditAttributeConverter with @JsonFormat millisecond
        // precision. Normalize in-memory nanosecond timestamps to millis before comparison.
        bookingResult.getBooking().getDetails().forEach(d -> {
            Audit a = d.getAudit();
            if (a != null) {
                if (a.getCreatedDateUtc() != null)
                    a.setCreatedDateUtc(a.getCreatedDateUtc().truncatedTo(ChronoUnit.MILLIS));
                if (a.getLastModifiedDateUtc() != null)
                    a.setLastModifiedDateUtc(a.getLastModifiedDateUtc().truncatedTo(ChronoUnit.MILLIS));
            }
        });
        Assert.assertEquals(booking,bookingResult.getBooking());



    }


    @Test(groups = {"integration"})
    public void testMultipleRequestSameBooker_DiffShipmentId() throws Exception {

    	User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        // Create bookingrequest with ShipmentID
        BookingRequestContract request1 = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        String shipmentID = TestSupport.genRandomString("SHIPMENTID_");
        request1.setShipmentId(shipmentID);

        BookingService bookingService = newBookingService();
        request1.setChannel(Channel.WEB);
        BookingResult res = bookingService.request(booker, request1, null);

        verifyRequested(bookingService, booker, request1, res, Channel.WEB);
        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(),BookingDisposition.APPLIED);
        Assert.assertNotNull(res.getBooking());
        Assert.assertNotNull(res.getBooking().getDetails());
        Assert.assertNotNull(res.getBooking().getDetails().get(0));
        Assert.assertEquals(res.getBooking().getDetails().get(0).getShipmentId(),shipmentID);

        shipmentID = TestSupport.genRandomString("SHIPMENTID_");
        BookingRequestContract request2 = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        request2.setShipmentId(shipmentID);
        request2.setChannel(Channel.WEB);
        res = bookingService.request(booker, request2, null);

        verifyRequested(bookingService, booker, request2, res, Channel.WEB);
        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(),BookingDisposition.APPLIED);
        Assert.assertNotNull(res.getBooking());
        Assert.assertNotNull(res.getBooking().getDetails());
        Assert.assertNotNull(res.getBooking().getDetails().get(0));
        Assert.assertEquals(res.getBooking().getDetails().get(0).getShipmentId(),shipmentID);
    }

    @Test(groups = {"integration"})
    public void testMultipleRequestSameBooker_SameShipmentId_WithCancelled() throws Exception {

        // This test case is for testing if BookerID & ShipmentID
        // can be re-used only when there is no active booking.

    	User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        // Create bookingrequest with ShipmentID
        BookingRequestContract request1 = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        String shipmentID = TestSupport.genRandomString("SHIPMENTID_");
        request1.setShipmentId(shipmentID);

        BookingService bookingService = newBookingService();
        request1.setChannel(Channel.WEB);
        BookingResult res = bookingService.request(booker, request1, null);

        verifyRequested(bookingService, booker, request1, res, Channel.WEB);
        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(),BookingDisposition.APPLIED);
        Assert.assertNotNull(res.getBooking());
        Assert.assertNotNull(res.getBooking().getDetails());
        Assert.assertNotNull(res.getBooking().getDetails().get(0));
        Assert.assertEquals(res.getBooking().getDetails().get(0).getShipmentId(),shipmentID);


        // Send a cancellation request.
        CancelMessage cancelRequest = TestSupport.getBookingContractFromResource("cancel.json", CancelMessage.class);
        cancelRequest.setShipmentId(shipmentID);

        cancelRequest.setChannel(Channel.EDI);
        res = bookingService.cancel(booker, cancelRequest, null);
        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(),BookingDisposition.APPLIED);
        Assert.assertNotNull(res.getBooking());
        Assert.assertNotNull(res.getBooking().getDetails());
        Assert.assertNotNull(res.getBooking().getDetails().get(0));
        Assert.assertEquals(res.getBooking().getDetails().get(0).getShipmentId(),shipmentID);

        // Send the first request again. This should be accepted.
        request1 = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        request1.setShipmentId(shipmentID);
        request1.setChannel(Channel.WEB);
        res = bookingService.request(booker, request1, null);
        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(),BookingDisposition.APPLIED);
        Assert.assertNotNull(res.getBooking());
        Assert.assertNotNull(res.getBooking().getDetails());
        Assert.assertNotNull(res.getBooking().getDetails().get(0));
        Assert.assertEquals(res.getBooking().getDetails().get(0).getShipmentId(),shipmentID);


    }

    @Test(groups = {"integration"})
    public void testRequestWithCarrierScac() throws Exception {

    	User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request =
            TestSupport.getBookingContractFromResource("request_scac.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult res = bookingService.request(booker, request, null);

        verifyRequested(bookingService, booker, request, res, Channel.WEB);

        Assert.assertNotNull(res.getBooking().getBookerId());
        Assert.assertEquals(res.getBooking().getBookerId(), request.getBookerId());
        Assert.assertNotNull(res.getBooking().getCarrierId());
        Assert.assertEquals(res.getBooking().getCarrierId(), "888999");
    }

    @Test(groups = {"integration"})
    public void testRequestWithBookerAlias() throws Exception {

    	User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request =
            TestSupport.getBookingContractFromResource("request_alias.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult res = bookingService.request(booker, request, null);

        verifyRequested(bookingService, booker, request, res, Channel.WEB);

        Assert.assertEquals(res.getBooking().getBookerId(), "999999");
        Assert.assertEquals(res.getBooking().getCarrierId(), "888999");
    }

    @Test(groups = {"integration"}, enabled = false)
    public void testRequestWithBookerAliasAndCarrierScac() throws Exception {

    	User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request =
            TestSupport.getBookingContractFromResource("request_alias_scac.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult res = bookingService.request(booker, request, null);

        verifyRequested(bookingService, booker, request, res, Channel.WEB);

        Assert.assertNotNull(res.getBooking().getBookerId());
        Assert.assertEquals(res.getBooking().getBookerId(), "999999");
        Assert.assertNotNull(res.getBooking().getCarrierId());
        Assert.assertEquals(res.getBooking().getCarrierId(), "888999");
    }

    private void verifyAcknowleged(
        BookingService bookingService, InttraPrincipal booker, Contract request, Contract acknowledge, BookingResult res)
        throws Exception {

        Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);

        BookingLocator bookingLocator = bookingService.getBookingLocator();
        Booking booking = bookingLocator.findByBookingId(res.getBooking().getBookingId());

        Assert.assertNotNull(booking);
        Assert.assertNotNull(booking.getBookingId());
        Assert.assertNotNull(booking.getBookerId());
        Assert.assertEquals(booking.getBookerId(), request.getBookerId());
        Assert.assertNotNull(booking.getCarrierId());
        Assert.assertEquals(booking.getCarrierId(), request.getCarrierId());
        Assert.assertNotNull(booking.calcState());
        Assert.assertEquals(booking.calcState(), BookingState.PENDING);
        Assert.assertNotNull(booking.getChannel());
        Assert.assertEquals(booking.getChannel(), booker instanceof User ? Channel.WEB : Channel.EDI);

        BookingDetailDao bookingDetailDao = bookingService.getBookingDetailDao();
        List<BookingDetail> details = bookingDetailDao.findByBookingId(booking.getBookingId());

        Assert.assertNotNull(details);
        Assert.assertTrue(details.size() == 2);

        int last = details.size() - 1;
        BookingDetail detail = details.get(last);
        Assert.assertNotNull(detail.getBookingId());
        Assert.assertEquals(detail.getBookingId(), booking.getBookingId());
    }

    @Test(groups = { "integration" })
    public void testRequestAcknowledge() throws Exception {

    	User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);

        BookingResult res0 = bookingService.request(booker, request, null);

        User carrier = TestSupport.genRandomUser(888999, "BOOKING_CPD");

        ConfirmPendingMessage acknowledge =
            TestSupport.getBookingContractFromResource("acknowledge.json", ConfirmPendingMessage.class);
        acknowledge.setInttraReference(res0.getBooking().getInttraReferenceNumber());

        acknowledge.setChannel(Channel.WEB);
        BookingResult res1 = bookingService.pending(carrier, acknowledge, null);

        verifyAcknowleged(bookingService, booker, request, acknowledge, res1);
    }

    @Test(groups = { "integration" })
    public void testRequestAcknowledgeMin() throws Exception {

    	User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request_min.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult res0 = bookingService.request(booker, request, null);

        verifyRequested(bookingService, booker, request, res0, Channel.WEB);

        User carrier = TestSupport.genRandomUser(888999, "BOOKING_CPD");

        ConfirmPendingMessage acknowledge =
            TestSupport.getBookingContractFromResource("pending_min.json", ConfirmPendingMessage.class);

        acknowledge.setInttraReference(res0.getBooking().getInttraReferenceNumber());

        acknowledge.setChannel(Channel.WEB);

        BookingResult res1 = bookingService.pending(carrier, acknowledge, null);

        verifyAcknowleged(bookingService, booker, request, acknowledge, res1);
    }


    @Test(groups = { "integration"}, enabled = false) // XXX FIXME when this is implemented again
    public void testRequestAcknowledgeWithCarrierReferenceNumber() throws Exception {

    	User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult res0 = bookingService.request(booker, request, null);

        User carrier = TestSupport.genRandomUser(888999, "BOOKING_CPD");

        ConfirmPendingMessage acknowledge =
            TestSupport.getBookingContractFromResource(
                "acknowledge_carrier_reference_num.json", ConfirmPendingMessage.class);
        acknowledge.setInttraReference(res0.getBooking().getInttraReferenceNumber());

        acknowledge.setChannel(Channel.WEB);

        BookingResult res1 = bookingService.pending(carrier, acknowledge, null);

        verifyAcknowleged(bookingService, booker, request, acknowledge, res1);

        Assert.assertNotNull(res1.getBooking());
        Assert.assertNotNull(res1.getBooking().getCarrierReferenceNumber());
        Assert.assertEquals(res1.getBooking().getCarrierReferenceNumber(), "800000-123456");
    }

    @Test(groups = { "integration" })
    public void testRequestAcknowledgeCancel() throws Exception {

    	User booker = TestSupport.genRandomUser(999999,  "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);

        BookingResult res0 = bookingService.request(booker, request, null);

        User carrier = TestSupport.genRandomUser(888999, "BOOKING_CPD");

        ConfirmPendingMessage acknowledge =
            TestSupport.getBookingContractFromResource("acknowledge.json", ConfirmPendingMessage.class);
        acknowledge.setInttraReference(res0.getBooking().getInttraReferenceNumber());

        acknowledge.setChannel(Channel.WEB);

        BookingResult res1 = bookingService.pending(carrier, acknowledge, null);

        verifyAcknowleged(bookingService, booker, request, acknowledge, res1);

        CancelMessage cancel = TestSupport.getBookingContractFromResource("cancel.json", CancelMessage.class);
        cancel.setInttraReference(res0.getBooking().getInttraReferenceNumber());

        cancel.setChannel(Channel.WEB);

        BookingResult res2 = bookingService.cancel(booker, cancel, null);

        verifyCancelled(bookingService, booker, request, cancel, res2, Channel.WEB);
    }

    @Test(groups = { "integration" })
    public void testRequestCancelByInttraReference() throws Exception {

    	User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);

        BookingResult res0 = bookingService.request(booker, request, null);

        CancelMessage cancel = TestSupport.getBookingContractFromResource("cancel_inttrareference.json", CancelMessage.class);
        cancel.setInttraReference(res0.getBooking().getInttraReferenceNumber());
        cancel.setChannel(Channel.WEB);

        BookingResult res2 = bookingService.cancel(booker, cancel, null);

        verifyCancelled(bookingService, booker, request, cancel, res2, Channel.WEB);
    }

    private void verifyCancelled(
        BookingService bookingService, InttraPrincipal booker, Contract request, Contract cancel, BookingResult res, Channel expectedChannel)
        throws Exception {

        Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);

        BookingLocator bookingLocator = bookingService.getBookingLocator();
        Booking booking = bookingLocator.findByBookingId(res.getBooking().getBookingId());

        Assert.assertNotNull(booking);
        Assert.assertNotNull(booking.getBookingId());
        Assert.assertNotNull(booking.getBookerId());
        Assert.assertEquals(booking.getBookerId(), request.getBookerId());
        Assert.assertNotNull(booking.getCarrierId());
        Assert.assertEquals(booking.getCarrierId(), request.getCarrierId());
        Assert.assertNotNull(booking.calcState());
        Assert.assertEquals(booking.calcState(), BookingState.CANCEL);
        Assert.assertNotNull(booking.getChannel());
        Assert.assertEquals(booking.getChannel(), expectedChannel);

        BookingDetailDao bookingDetailDao = bookingService.getBookingDetailDao();
        List<BookingDetail> details = bookingDetailDao.findByBookingId(booking.getBookingId());

        int last = details.size() - 1;
        BookingDetail detail = details.get(last);
        Assert.assertNotNull(detail.getBookingId());
        Assert.assertEquals(detail.getBookingId(), booking.getBookingId());
    }

    @Test(groups = { "integration" })
    public void testRequestAcknowledgeAmend() throws Exception {

        User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult res0 = bookingService.request(booker, request, null);

        User carrier = TestSupport.genRandomUser(888999, "BOOKING_CPD");

        ConfirmPendingMessage acknowledge =
                TestSupport.getBookingContractFromResource("acknowledge.json", ConfirmPendingMessage.class);
        acknowledge.setInttraReference(res0.getBooking().getInttraReferenceNumber());

        acknowledge.setChannel(Channel.WEB);

        BookingResult res1 = bookingService.pending(carrier, acknowledge, null);

        verifyAcknowleged(bookingService, booker, request, acknowledge, res1);

        BookingRequestContract amend = TestSupport.getBookingContractFromResource("amend.json", BookingRequestContract.class);
        amend.setInttraReference(res0.getBooking().getInttraReferenceNumber());

        amend.setChannel(Channel.WEB);

        BookingResult res2 = bookingService.amend(booker, amend, null);

        verifyAmended(bookingService, booker, request, amend, res2);
    }

    @Test(groups = { "integration" })
    public void testRequestAcknowledgeAmendWithoutInttraRef() throws Exception {

        User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        request.setShipmentId("shipmentId");

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);

        BookingResult res0 = bookingService.request(booker, request, null);

        User carrier = TestSupport.genRandomUser(888999, "BOOKING_CPD");

        ConfirmPendingMessage acknowledge =
                TestSupport.getBookingContractFromResource("acknowledge.json", ConfirmPendingMessage.class);
        acknowledge.setInttraReference(res0.getBooking().getInttraReferenceNumber());

        acknowledge.setChannel(Channel.WEB);

        BookingResult res1 = bookingService.pending(carrier, acknowledge, null);

        verifyAcknowleged(bookingService, booker, request, acknowledge, res1);

        BookingRequestContract amend = TestSupport.getBookingContractFromResource("amend.json", BookingRequestContract.class);
        amend.setShipmentId("shipmentId");
        amend.setChannel(Channel.WEB);
        BookingResult res2 = bookingService.amend(booker, amend, null);

        verifyAmended(bookingService, booker, request, amend, res2);
    }

    private void verifyAmended(
            BookingService bookingService, InttraPrincipal booker, Contract request, Contract amend, BookingResult res)
            throws Exception {

            Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);

            BookingLocator bookingLocator = bookingService.getBookingLocator();
            Booking booking = bookingLocator.findByBookingId(res.getBooking().getBookingId());

            Assert.assertNotNull(booking);
            Assert.assertNotNull(booking.getBookingId());
            Assert.assertNotNull(booking.getBookerId());
            Assert.assertEquals(booking.getBookerId(), request.getBookerId());
            Assert.assertNotNull(booking.getCarrierId());
            Assert.assertEquals(booking.getCarrierId(), request.getCarrierId());
            Assert.assertNotNull(booking.calcState());
            Assert.assertEquals(booking.calcState(), BookingState.AMEND);
            Assert.assertNotNull(booking.getChannel());
            Assert.assertEquals(booking.getChannel(), booker instanceof User ? Channel.WEB : Channel.EDI);

            BookingDetailDao bookingDetailDao = bookingService.getBookingDetailDao();
            List<BookingDetail> details = bookingDetailDao.findByBookingId(booking.getBookingId());

            Assert.assertNotNull(details);
            Assert.assertTrue(details.size() == 3);

            int last = details.size() - 1;
            BookingDetail detail = details.get(last);
            Assert.assertNotNull(detail.getBookingId());
            Assert.assertEquals(detail.getBookingId(), booking.getBookingId());
            Assert.assertEquals(detail.getPayload(), amend);
        }

    @Test(groups = { "integration" })
    public void testChildRequestParentAmend() throws Exception {

    	User booker = TestSupport.genRandomUser(999997, "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request_child.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult res0 = bookingService.request(booker, request, null);

        User carrier = TestSupport.genRandomUser(888999, "BOOKING_RAC");

        ConfirmPendingMessage acknowledge =
            TestSupport.getBookingContractFromResource("acknowledge_child.json", ConfirmPendingMessage.class);
        acknowledge.setInttraReference(res0.getBooking().getInttraReferenceNumber());

        acknowledge.setChannel(Channel.WEB);
        BookingResult res1 = bookingService.pending(carrier, acknowledge, null);

        verifyAcknowleged(bookingService, booker, request, acknowledge, res1);

        User bookerParent = TestSupport.genRandomUser(999997, "BOOKING_RAC");

        BookingRequestContract amend = TestSupport.getBookingContractFromResource("amend_child.json", BookingRequestContract.class);
        amend.setInttraReference(res0.getBooking().getInttraReferenceNumber());

        amend.setChannel(Channel.WEB);
        BookingResult res2 = bookingService.amend(bookerParent, amend, null);

        verifyAmended(bookingService, booker, request, amend, res2);
    }

    @Test(groups = { "integration"})
    public void testChildRequestParentCancel() throws Exception {

        // Submitter party (999994) is child of booker parent (999997)
    	User booker = TestSupport.genRandomUser(999994, "BOOKING_RAC");
    
        // request_child.json has Booker as 999997 which is the global parent
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request_child.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();
    
        //only in API requests, submitter party can be different than booker party in Booking Requests 
        request.setChannel(Channel.API);

        BookingResult res0 = bookingService.request(booker, request, null);

        User carrier = TestSupport.genRandomUser(888999, "BOOKING_RAC");

        ConfirmPendingMessage acknowledge =
            TestSupport.getBookingContractFromResource("acknowledge_child.json", ConfirmPendingMessage.class);
        acknowledge.setInttraReference(res0.getBooking().getInttraReferenceNumber());

        acknowledge.setChannel(Channel.WEB)
        ;
        BookingResult res1 = bookingService.pending(carrier, acknowledge, null);

        verifyAcknowleged(bookingService, booker, request, acknowledge, res1);

        User bookerParent = TestSupport.genRandomUser(999997, "BOOKING_RAC");

        CancelMessage cancel = TestSupport.getBookingContractFromResource("cancel_child.json", CancelMessage.class);
        cancel.setInttraReference(res0.getBooking().getInttraReferenceNumber());
    
        //only in API requests, submitter party can be different than booker party in Booking RAC 
        cancel.setChannel(Channel.API);
        BookingResult res2 = bookingService.cancel(bookerParent, cancel, null);

        verifyCancelled(bookingService, booker, request, cancel, res2, Channel.API);
    }

    @Test(groups = { "integration" })
    public void testAuthorizedAmend() throws Exception {

    	User booker = TestSupport.genRandomUser(999997, "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request_child.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);

        BookingResult res0 = bookingService.request(booker, request, null);

        User carrier = TestSupport.genRandomUser(888999, "BOOKING_RAC");

        ConfirmPendingMessage acknowledge =
                TestSupport.getBookingContractFromResource("acknowledge_child.json", ConfirmPendingMessage.class);
        acknowledge.setInttraReference(res0.getBooking().getInttraReferenceNumber());

        acknowledge.setChannel(Channel.WEB);
        BookingResult res1 = bookingService.pending(carrier, acknowledge, null);

        verifyAcknowleged(bookingService, booker, request, acknowledge, res1);

        User bookerParent = TestSupport.genRandomUser(999997, "BOOKING_RAC");

        BookingRequestContract amend = TestSupport.getBookingContractFromResource("amend_child.json", BookingRequestContract.class);
        amend.setInttraReference(res0.getBooking().getInttraReferenceNumber());
        amend.setChannel(Channel.WEB);
        
        bookingService.amend(bookerParent, amend, null);

    }

    @Test(groups = { "integration" }, expectedExceptions = AuthorizationException.class, expectedExceptionsMessageRegExp = ".* is not authorized to amend this booking\\.")
    public void testUnauthorizedAmend() throws Exception {

    	User booker = TestSupport.genRandomUser(999994, "BOOKING_RAC");

    	// request_child.json has Booker as 999997 which is the global parent
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request_child.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();
    
        //only in API requests, submitter party can be different than booker party in Booking Requests 
        request.setChannel(Channel.API); 

        BookingResult res0 = bookingService.request(booker, request, null);

        User carrier = TestSupport.genRandomUser(888999, "BOOKING_CPD");

        ConfirmPendingMessage acknowledge =
            TestSupport.getBookingContractFromResource("acknowledge_child.json", ConfirmPendingMessage.class);
        acknowledge.setInttraReference(res0.getBooking().getInttraReferenceNumber());

        acknowledge.setChannel(Channel.WEB);
        BookingResult res1 = bookingService.pending(carrier, acknowledge, null);

        verifyAcknowleged(bookingService, booker, request, acknowledge, res1);

        // API Submitter can submit amend only when the submitter is part of the parent-child relationship
        // (Submitter company 999998 is not in hierarchy of Global Parent 999997)
        User bookerParent = TestSupport.genRandomUser(999998, "BOOKING_RAC");

        BookingRequestContract amend = TestSupport.getBookingContractFromResource("amend_child.json", BookingRequestContract.class);
        amend.setInttraReference(res0.getBooking().getInttraReferenceNumber());
    
        //only in API channel, submitter party can be different than booker party in Booking RAC 
        amend.setChannel(Channel.API); 
        bookingService.amend(bookerParent, amend, null);

    }

    @Test(groups = { "integration" }, expectedExceptions = AuthorizationException.class, expectedExceptionsMessageRegExp = ".* is not authorized to cancel this booking\\.")
    public void testUnauthorizedCancel() throws Exception {

    	User booker = TestSupport.genRandomUser(999994, "BOOKING_RAC");
    
        // request_child.json has Booker as 999997 which is the global parent
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request_child.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();
    
        //only in API requests, submitter party can be different than booker party in Booking Requests 
        request.setChannel(Channel.API);

        BookingResult res0 = bookingService.request(booker, request, null);

        User carrier = TestSupport.genRandomUser(888999, "BOOKING_CPD");

        ConfirmPendingMessage acknowledge =
            TestSupport.getBookingContractFromResource("acknowledge_child.json", ConfirmPendingMessage.class);
        acknowledge.setInttraReference(res0.getBooking().getInttraReferenceNumber());

        acknowledge.setChannel(Channel.WEB);

        BookingResult res1 = bookingService.pending(carrier, acknowledge, null);

        verifyAcknowleged(bookingService, booker, request, acknowledge, res1);
    
        // API Submitter can submit cancel only when the submitter is part of the parent-child relationship
        // (Submitter company 999998 is not in hierarchy of Global Parent 999997)
        User bookerParent = TestSupport.genRandomUser(999998, "BOOKING_RAC");

        CancelMessage cancel = TestSupport.getBookingContractFromResource("cancel_child.json", CancelMessage.class);
        cancel.setInttraReference(res0.getBooking().getInttraReferenceNumber());
    
        //only in API channel, submitter party can be different than booker party in Booking RAC 
        cancel.setChannel(Channel.API);
        bookingService.cancel(bookerParent, cancel, null);
    }

    @Test(groups = {"integration"})
    public void testRequestConfirmed() throws Exception {
        testRequestResponse("request.json","confirm.json");
    }

    @Test(groups = {"integration"})
    public void testRequestPending() throws Exception {
        testRequestResponse("request.json","pending.json");
    }

    @Test(groups = {"integration"})
    public void testRequestDecline() throws Exception {

    	User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();
        request.setChannel(Channel.WEB);
        BookingResult res = bookingService.request(booker, request, null);
        verifyRequested(bookingService, booker, request, res, Channel.WEB);

        Assert.assertNotNull(res.getBooking());
        Assert.assertNotNull(res.getBooking().getBookingId());
        Assert.assertNotNull(res.getBooking().getBookerId());
        Assert.assertEquals(res.getBooking().getBookerId(), request.getBookerId());
        Assert.assertNotNull(res.getBooking().getCarrierId());
        Assert.assertEquals(res.getBooking().getCarrierId(), request.getCarrierId());

        DeclineReplaceMessage declineReplaceMessage = TestSupport.getBookingContractFromResource("decline.json", DeclineReplaceMessage.class);
        declineReplaceMessage.setInttraReference(res.getBooking().getInttraReferenceNumber());

        declineReplaceMessage.setChannel(Channel.WEB);
        BookingResult declineResult = bookingService.decline(booker, declineReplaceMessage, null); // XXX should be sent as carrier

        Assert.assertNotNull(declineResult.getBooking());
        Assert.assertNotNull(declineResult.getBooking().getCarrierId());
        Assert.assertEquals(declineResult.getBooking().getCarrierId(), request.getCarrierId());
    }


    private void testRequestResponse(String bookingRequestFileName, String bookingConfirmFileName) throws Exception{

    	User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource(bookingRequestFileName, BookingRequestContract.class);

        BookingService bookingService = newBookingService();
        request.setChannel(Channel.WEB);
        BookingResult res = bookingService.request(booker, request, null);
        verifyRequested(bookingService, booker, request, res, Channel.WEB);

        Assert.assertNotNull(res.getBooking());
        Assert.assertNotNull(res.getBooking().getBookingId());
        Assert.assertNotNull(res.getBooking().getBookerId());
        Assert.assertEquals(res.getBooking().getBookerId(), request.getBookerId());
        Assert.assertNotNull(res.getBooking().getCarrierId());
        Assert.assertEquals(res.getBooking().getCarrierId(), request.getCarrierId());

        ConfirmPendingMessage confirmPendingMessage = TestSupport.getBookingContractFromResource(bookingConfirmFileName, ConfirmPendingMessage.class);
        confirmPendingMessage.setInttraReference(res.getBooking().getInttraReferenceNumber());
        confirmPendingMessage.setCarrierReferenceNumber(TestSupport.genRandomString("CARRIER_REFERENCE_"));
        confirmPendingMessage.setChannel(Channel.WEB);
        BookingResult confirmResult = bookingService.confirm(booker, confirmPendingMessage, null); // XXX should be sent as carrier

        Assert.assertNotNull(confirmResult.getBooking());
        Assert.assertNotNull(confirmResult.getBooking().getBookingId());
        Assert.assertNotNull(confirmResult.getBooking().getBookerId());
        Assert.assertEquals(confirmResult.getBooking().getBookerId(), request.getBookerId());
        Assert.assertNotNull(confirmResult.getBooking().getCarrierId());
        Assert.assertEquals(confirmResult.getBooking().getCarrierId(), request.getCarrierId());
    }
    

    @Test(groups = {"integration"})
    public void testRequestLocationEnrichment() throws Exception {

        User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request_loc.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);

        BookingResult res = bookingService.request(booker, request, null);

        verifyRequested(bookingService, booker, request, res, Channel.WEB);

        Assert.assertNotNull(res.getBooking().getBookerId());
        Assert.assertEquals(res.getBooking().getBookerId(), request.getBookerId());
        Assert.assertNotNull(res.getBooking().getCarrierId());
        Assert.assertEquals(res.getBooking().getCarrierId(), request.getCarrierId());

        Thread.sleep(3000);

        Searcher searcher = getInstance(Searcher.class);

        SearchResult searchResult = searcher.findByInttraReferenceNumber(booker, res.getBooking().getInttraReferenceNumber());
        Assert.assertNotNull(searchResult);
		Assert.assertTrue(searchResult.isSucceeded(), searchResult.getErrorMessage());
		Assert.assertTrue(searchResult.getTotal() > 0);

		IndexedBooking indexedBooking = JsonSupport.fromJson(searchResult.getSourceAsStringList().get(0), IndexedBooking.class);

		Assert.assertNotNull(indexedBooking);

		IndexedLocation placeOfCarrierReceipt = indexedBooking.getPlaceOfCarrierReceipt();

		Assert.assertNotNull(placeOfCarrierReceipt);
		Assert.assertEquals(placeOfCarrierReceipt.getCity(), "Santa Coloma");
		Assert.assertEquals(placeOfCarrierReceipt.getCountryName(), "ANDORRA");
		Assert.assertEquals(placeOfCarrierReceipt.getSubdivision(), null);
		Assert.assertEquals(placeOfCarrierReceipt.getCountryCodeValue(), "AD");
		Assert.assertEquals(placeOfCarrierReceipt.getCountryCodeType(), CountryIdentifierType.ISOAlpha2.toString());
		Assert.assertEquals(placeOfCarrierReceipt.getIdentifierValue(), "ADSCO");
		Assert.assertEquals(placeOfCarrierReceipt.getIdentifierType(), LocationIdentifierType.UNLOC);

		LocalDateTime estimatedDepartureDate = indexedBooking.getPlaceOfCarrierReceiptEstimatedDepartureDate();
		Assert.assertNotNull(estimatedDepartureDate);

		IndexedLocation placeOfCarrierDelivery = indexedBooking.getPlaceOfCarrierDelivery();

		Assert.assertNotNull(placeOfCarrierDelivery);
		Assert.assertEquals(placeOfCarrierDelivery.getCity(), "Sant Julia de Loria");
		Assert.assertEquals(placeOfCarrierDelivery.getCountryName(), "ANDORRA");
		Assert.assertEquals(placeOfCarrierDelivery.getSubdivision(), null);
		Assert.assertEquals(placeOfCarrierDelivery.getCountryCodeValue(), "AD");
		Assert.assertEquals(placeOfCarrierDelivery.getCountryCodeType(), CountryIdentifierType.ISOAlpha2.toString());
		Assert.assertEquals(placeOfCarrierDelivery.getIdentifierValue(), "ADSJL");
		Assert.assertEquals(placeOfCarrierDelivery.getIdentifierType(), LocationIdentifierType.UNLOC);

		LocalDateTime latestDeliveryDate = indexedBooking.getPlaceOfCarrierDeliveryLatestDeliveryDate();
		Assert.assertNotNull(latestDeliveryDate);

		Assert.assertNull(indexedBooking.getPortOfLoad());
		Assert.assertNull(indexedBooking.getPortOfLoadEstimatedDepartureDate());


    }

    @Test(groups = {"integration"})
    public void testRequestConfirmLocationEnrichment() throws Exception {

        User booker = TestSupport.genRandomUser(999999, "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request_loc.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);

        BookingResult res0 = bookingService.request(booker, request, null);

        verifyRequested(bookingService, booker, request, res0, Channel.WEB);

        User carrier = TestSupport.genRandomUser(888999, "BOOKING_CPD");

        ConfirmPendingMessage confirm = TestSupport.getBookingContractFromResource("confirm_loc.json", ConfirmPendingMessage.class);
        confirm.setInttraReference(res0.getBooking().getInttraReferenceNumber());
        confirm.setChannel(Channel.WEB);
        BookingResult res1 = bookingService.confirm(carrier, confirm, null);

        Assert.assertNotNull(res1.getBooking());
        Assert.assertNotNull(res1.getBooking().getBookingId());
        Assert.assertNotNull(res1.getBooking().getBookerId());
        Assert.assertEquals(res1.getBooking().getBookerId(), request.getBookerId());
        Assert.assertNotNull(res1.getBooking().getCarrierId());
        Assert.assertEquals(res1.getBooking().getCarrierId(), request.getCarrierId());

        Thread.sleep(3000);

        Searcher searcher = getInstance(Searcher.class);

        SearchResult searchResult = searcher.findByInttraReferenceNumber(booker, res1.getBooking().getInttraReferenceNumber());
        Assert.assertNotNull(searchResult);
		Assert.assertTrue(searchResult.isSucceeded(), searchResult.getErrorMessage());
		Assert.assertTrue(searchResult.getTotal() > 0);

		IndexedBooking indexedBooking = JsonSupport.fromJson(searchResult.getSourceAsStringList().get(0), IndexedBooking.class);

		Assert.assertNotNull(indexedBooking);

		IndexedLocation placeOfCarrierReceipt = indexedBooking.getPlaceOfCarrierReceipt();

		Assert.assertNotNull(placeOfCarrierReceipt);
		Assert.assertEquals(placeOfCarrierReceipt.getCity(), "Dalian");
		Assert.assertEquals(placeOfCarrierReceipt.getCountryName(), "CHINA");
		Assert.assertEquals(placeOfCarrierReceipt.getSubdivision(), "Liaoning");
		Assert.assertEquals(placeOfCarrierReceipt.getCountryCodeValue(), "CN");
		Assert.assertEquals(placeOfCarrierReceipt.getCountryCodeType(), CountryIdentifierType.ISOAlpha2.toString());
		Assert.assertEquals(placeOfCarrierReceipt.getIdentifierValue(), "CNDAL");
		Assert.assertEquals(placeOfCarrierReceipt.getIdentifierType(), LocationIdentifierType.UNLOC);

		LocalDateTime estimatedDepartureDate = indexedBooking.getPlaceOfCarrierReceiptEstimatedDepartureDate();
		Assert.assertNotNull(estimatedDepartureDate);

		IndexedLocation placeOfCarrierDelivery = indexedBooking.getPlaceOfCarrierDelivery();

		Assert.assertNotNull(placeOfCarrierDelivery);
		Assert.assertEquals(placeOfCarrierDelivery.getCity(), "Savannah");
		Assert.assertEquals(placeOfCarrierDelivery.getCountryName(), "UNITED STATES");
		Assert.assertEquals(placeOfCarrierDelivery.getSubdivision(), "Georgia");
		Assert.assertEquals(placeOfCarrierDelivery.getCountryCodeValue(), "US");
		Assert.assertEquals(placeOfCarrierDelivery.getCountryCodeType(), CountryIdentifierType.ISOAlpha2.toString());
		Assert.assertEquals(placeOfCarrierDelivery.getIdentifierValue(), "USSAV");
		Assert.assertEquals(placeOfCarrierDelivery.getIdentifierType(), LocationIdentifierType.UNLOC);

		LocalDateTime estimatedArrivalDate = indexedBooking.getPlaceOfCarrierDeliveryEstimatedArrivalDate();
		Assert.assertNotNull(estimatedArrivalDate);

		IndexedLocation portOfLoad = indexedBooking.getPortOfLoad();

		Assert.assertNotNull(portOfLoad);
		Assert.assertEquals(portOfLoad.getCity(), "Shanghai Hongqiao International Apt");
		Assert.assertEquals(portOfLoad.getCountryName(), "CHINA");
		Assert.assertEquals(portOfLoad.getSubdivision(), "Shanghai");
		Assert.assertEquals(portOfLoad.getCountryCodeValue(), "CN");
		Assert.assertEquals(portOfLoad.getCountryCodeType(), CountryIdentifierType.ISOAlpha2.toString());
		Assert.assertEquals(portOfLoad.getIdentifierValue(), "CNSHA");
		Assert.assertEquals(portOfLoad.getIdentifierType(), LocationIdentifierType.UNLOC);

		LocalDateTime portOfLoadEstimatedDepartureDate = indexedBooking.getPortOfLoadEstimatedDepartureDate();
		Assert.assertNotNull(portOfLoadEstimatedDepartureDate);

    }

    private void verifyConfirm(
            BookingService bookingService, InttraPrincipal booker, Contract request, Contract confirm, BookingResult res, int numDetails)
            throws Exception {

            Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);

            BookingLocator bookingLocator = bookingService.getBookingLocator();
            Booking booking = bookingLocator.findByBookingId(res.getBooking().getBookingId());

            Assert.assertNotNull(booking);
            Assert.assertNotNull(booking.getBookingId());
            Assert.assertNotNull(booking.getBookerId());
            Assert.assertEquals(booking.getBookerId(), request.getBookerId());
            Assert.assertNotNull(booking.getCarrierId());
            Assert.assertEquals(booking.getCarrierId(), request.getCarrierId());
            Assert.assertNotNull(booking.calcState());
            Assert.assertEquals(booking.calcState(), BookingState.CONFIRM);
            Assert.assertNotNull(booking.getChannel());
            Assert.assertEquals(booking.getChannel(), booker instanceof User ? Channel.WEB : Channel.EDI);

            BookingDetailDao bookingDetailDao = bookingService.getBookingDetailDao();
            List<BookingDetail> details = bookingDetailDao.findByBookingId(booking.getBookingId());

            Assert.assertNotNull(details);
            Assert.assertTrue(details.size() == numDetails);

            int last = details.size() - 1;
            BookingDetail detail = details.get(last);
            Assert.assertNotNull(detail.getBookingId());
            Assert.assertEquals(detail.getBookingId(), booking.getBookingId());
        }

    @Test(groups = { "integration" })
    public void testRequestConfirmCancel() throws Exception {

    	User booker = TestSupport.genRandomUser(999999,  "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);

        BookingResult res0 = bookingService.request(booker, request, null);

        User carrier = TestSupport.genRandomUser(888999, "BOOKING_CPD");

        ConfirmPendingMessage confirm =
            TestSupport.getBookingContractFromResource("confirm.json", ConfirmPendingMessage.class);
        confirm.setInttraReference(res0.getBooking().getInttraReferenceNumber());
        confirm.setCarrierReferenceNumber(TestSupport.genRandomString("CARRIER_REF_NUM_"));
        confirm.setChannel(Channel.WEB);

        BookingResult res1 = bookingService.confirm(carrier, confirm, null);

        verifyConfirm(bookingService, booker, request, confirm, res1, 2);

        CancelMessage cancel = TestSupport.getBookingContractFromResource("cancel.json", CancelMessage.class);
        cancel.setInttraReference(res0.getBooking().getInttraReferenceNumber());

        cancel.setChannel(Channel.WEB);
        BookingResult res2 = bookingService.cancel(booker, cancel, null);

        verifyCancelled(bookingService, booker, request, cancel, res2, Channel.WEB);
    }

    @Test(groups = {"integration"})    
    public void testRequestConfirmSplit() throws Exception {

    	User booker = TestSupport.genRandomUser(999999,  "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult res0 = bookingService.request(booker, request, null);

        User carrier = TestSupport.genRandomUser(888999, "BOOKING_CPD");

        String originalCarrierReferenceNumber = "CarrierSorce Booking Number";
        ConfirmPendingMessage confirm =
            TestSupport.getBookingContractFromResource("confirm.json", ConfirmPendingMessage.class);
        confirm.setInttraReference(res0.getBooking().getInttraReferenceNumber());
        confirm.setCarrierReferenceNumber(originalCarrierReferenceNumber);

        confirm.setChannel(Channel.WEB);
        BookingResult res1 = bookingService.confirm(carrier, confirm, null);

        verifyConfirm(bookingService, booker, request, confirm, res1, 2);

        String splitCarrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");
        ConfirmPendingMessage split =
                TestSupport.getBookingContractFromResource("split.json", ConfirmPendingMessage.class);
        split.setInttraReference(res0.getBooking().getInttraReferenceNumber());
        split.setCarrierReferenceNumber(splitCarrierReferenceNumber);

        split.setChannel(Channel.WEB);
        BookingResult res2 = bookingService.confirm(carrier, split, null);

        Assert.assertNotEquals(res2.getBooking().getInttraReferenceNumber(), res0.getBooking().getInttraReferenceNumber());
        Assert.assertEquals(res2.getBooking().getOriginalInttraReferenceNumber(), res1.getBooking().getInttraReferenceNumber());
        Assert.assertEquals(res2.getBooking().calcCarrierReferenceNumber(), splitCarrierReferenceNumber);
        Assert.assertEquals(res2.getBooking().calcCarrierSourceBookingNumber(), originalCarrierReferenceNumber);

        verifyConfirm(bookingService, booker, request, split, res2, 3);
    }

    @Test(groups = {"integration"})
    public void testRequestConfirmSplitReconfirmSplit() throws Exception {

    	User booker = TestSupport.genRandomUser(999999,  "BOOKING_RAC");

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.WEB);
        BookingResult res0 = bookingService.request(booker, request, null);

        User carrier = TestSupport.genRandomUser(888999, "BOOKING_CPD");

        String originalCarrierReferenceNumber = TestSupport.genRandomString("CARRIER_REF_");
        ConfirmPendingMessage confirm =
            TestSupport.getBookingContractFromResource("confirm.json", ConfirmPendingMessage.class);
        confirm.setInttraReference(res0.getBooking().getInttraReferenceNumber());
        confirm.setCarrierReferenceNumber(originalCarrierReferenceNumber);
        confirm.setChannel(Channel.WEB);
        BookingResult res1 = bookingService.confirm(carrier, confirm, null);

        verifyConfirm(bookingService, booker, request, confirm, res1, 2);

        String splitCarrierReferenceNumber = TestSupport.genRandomString("CARRIER_REF_");
        ConfirmPendingMessage split =
                TestSupport.getBookingContractFromResource("split.json", ConfirmPendingMessage.class);
        split.setInttraReference(res0.getBooking().getInttraReferenceNumber());
        split.setCarrierReferenceNumber(splitCarrierReferenceNumber);
        split.getReferences().stream()
        .filter(x -> x.getReferenceType() == BCReferenceType.CarrierSourceBookingNumber)
        .findFirst()
        .ifPresent(x -> x.setReferenceValue(originalCarrierReferenceNumber));

        split.setChannel(Channel.WEB);
        BookingResult res2 = bookingService.confirm(carrier, split, null);

        Assert.assertNotEquals(res2.getBooking().getInttraReferenceNumber(), res0.getBooking().getInttraReferenceNumber());
        Assert.assertEquals(res2.getBooking().getOriginalInttraReferenceNumber(), res1.getBooking().getInttraReferenceNumber());
        Assert.assertEquals(res2.getBooking().calcCarrierReferenceNumber(), splitCarrierReferenceNumber);
        Assert.assertEquals(res2.getBooking().calcCarrierSourceBookingNumber(), originalCarrierReferenceNumber);

        verifyConfirm(bookingService, booker, request, split, res2, 3);

        ConfirmPendingMessage splitReconfirm =
                TestSupport.getBookingContractFromResource("split.json", ConfirmPendingMessage.class);
        splitReconfirm.setInttraReference(null); // omit inttra ref so booking is resolved via carrier ref
        splitReconfirm.setCarrierReferenceNumber(splitCarrierReferenceNumber);
        splitReconfirm.setSplit(false);
        splitReconfirm.setSplitDetails(null);
        splitReconfirm.getReferences().stream()
        .filter(x -> x.getReferenceType() == BCReferenceType.CarrierSourceBookingNumber)
        .findFirst()
        .ifPresent(x -> x.setReferenceValue(originalCarrierReferenceNumber));

        splitReconfirm.setChannel(Channel.WEB);

        BookingResult res3 = bookingService.confirm(carrier, splitReconfirm, null);

        Assert.assertEquals(res3.getBooking().getInttraReferenceNumber(), res2.getBooking().getInttraReferenceNumber());
        Assert.assertEquals(res3.getBooking().getOriginalInttraReferenceNumber(), res1.getBooking().getInttraReferenceNumber());
        Assert.assertEquals(res3.getBooking().calcCarrierReferenceNumber(), splitCarrierReferenceNumber);
        Assert.assertEquals(res3.getBooking().calcCarrierSourceBookingNumber(), originalCarrierReferenceNumber);

        verifyConfirm(bookingService, booker, request, splitReconfirm, res3, 4);

    }

    @Test(groups = {"integration"}, expectedExceptions = StateTransitionException.class)
    public void testProcessNonInttraDeclineSplit() {

        BookingService bookingService = newBookingService();
        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        TransactionParty carrier = SimpleParty.builder().partyRole(PartyRole.Carrier).partyScac("0BEL").partyName1(TestSupport.genRandomString("CARRIER_")).partyINTTRACompanyId("888999").build();
        TransactionParty booker = SimpleParty.builder().partyRole(PartyRole.Booker).partyName1(TestSupport.genRandomString("BOOKER_")).partyINTTRACompanyId("666666").build();

        DeclineReplaceMessage decline = new DeclineReplaceMessage();
        decline.setBookingState(BookingState.DECLINE);
        decline.setCarrierReferenceNumber(carrierReferenceNumber);
        decline.setGeneralComments(Collections.singletonList(TestSupport.genRandomString("CARRIER_Comments_")));
        decline.setCreationDate(new com.inttra.mercury.booking.model.Common.Artifacts.Date(
                DateFormat.CCYYMMDDHHMM.toString(LocalDateTime.now()),
                DateFormat.CCYYMMDDHHMM));
        decline.addTransactionParty(carrier);
        decline.addTransactionParty(booker);

        InttraPrincipal actor = TestSupport.genRandomClient(888999, "BOOKING_CPD");

        decline.setChannel(Channel.EDI);
        BookingResult result = bookingService.decline(actor, decline, new MetaData());

        Assert.assertNotNull(result);
        Assert.assertEquals(result.getDisposition(), BookingDisposition.APPLIED);
        Booking booking = result.getBooking();
        Assert.assertNotNull(booking);
        Assert.assertNotNull(booking.getInttraReferenceNumber());
        Assert.assertEquals(booking.calcState(), BookingState.DECLINE);

        String splitCarrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setBookingResponseType(BookingResponseType.Accepted);
        confirm.setCreationDate(new com.inttra.mercury.booking.model.Common.Artifacts.Date(
                DateFormat.CCYYMMDDHHMM.toString(LocalDateTime.now()),
                DateFormat.CCYYMMDDHHMM));
        confirm.setInttraReference(result.getBooking().getInttraReferenceNumber());
        confirm.setCarrierReferenceNumber(splitCarrierReferenceNumber);
        confirm.addReference(new BCReference(BCReferenceType.BookingNumber,splitCarrierReferenceNumber));
        confirm.addTransactionParties(carrier);
        confirm.addTransactionParties(booker);
        confirm.setSplit(true);
        confirm.setChannel(Channel.EDI);

        BookingResult splitResult = bookingService.confirm(actor, confirm, new MetaData());
    }

    @Test(groups = {"integration"})
    public void testIdGenerator() throws  Exception {
        int loopTimes = 1000 * 1000;
        Set<String> set = new HashSet<>();
        BookingService bookingService = newBookingService();
        IdGenerator idGenerator = bookingService.getIdGenerator();
        for(int i = 0; i < loopTimes; i++) {
            set.add(idGenerator.getUniqueId(null));
        }
        Assert.assertEquals(set.size(), loopTimes);
    }

    @Test(groups = {"integration"})
    public void testMultiThreadedIdGenerator() throws Exception {
        BookingService bookingService = newBookingService();
        IdGenerator idGenerator = bookingService.getIdGenerator();
        int loopTimes = 10 * 1000;
        int threadCount = 32;
        int resultCount = testMultiThread(threadCount, idGenerator, loopTimes);
        Assert.assertEquals(resultCount, loopTimes * threadCount);
    }
    private int testMultiThread(final int threadCount, IdGenerator idGenerator, int loopTimes) throws InterruptedException, ExecutionException {
        Callable<List<String>> task = () -> {
            List<String> idsOfSingleTask = new ArrayList<>();
            for (int i=0; i< loopTimes; i++) {
                String id = idGenerator.getUniqueId(null);
                idsOfSingleTask.add(id);
            }
            return idsOfSingleTask;
        };

        List<Callable<List<String>>> tasks = Collections.nCopies(threadCount, task);
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        List<Future<List<String>>> futures = executorService.invokeAll(tasks);
        List<String> allUniqueIds = Collections.synchronizedList(new ArrayList<>());
        for (Future<List<String>> future : futures) {
            allUniqueIds.addAll(future.get());
        }
        return allUniqueIds.size();
    }

    @Test(groups = {"integration"})
    public void testNonInttraHasMigratedParty() {

        BookingService bookingService = newBookingService();
        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        ConfirmPendingMessage confirm =
                TestSupport.getBookingContractFromResource("confirm.json", ConfirmPendingMessage.class);
        confirm.setInttraReference(null);
        confirm.setCarrierReferenceNumber(carrierReferenceNumber);
        InttraPrincipal actor = TestSupport.genRandomClient(888999, "BOOKING_CPD");
        confirm.setChannel(Channel.EDI);

        BookingResult result = bookingService.confirm(actor, confirm, new MetaData());
        Assert.assertFalse(result.getBooking().getLatestCarrierBookingDetail().getEnrichedAttributes().isBookingWithMigratedParties());
        Assert.assertNotNull(result);
        Assert.assertEquals(result.getDisposition(), BookingDisposition.APPLIED); // check for NIB booking with no migrated parties is removed

        confirm.setParties(Arrays.asList(TransactionParty.builder().partyINTTRACompanyId("666666").partyRole(PartyRole.Booker.name()).build(),
                TransactionParty.builder().partyINTTRACompanyId("888999").partyRole(PartyRole.Carrier.name()).build()));


        confirm.setCarrierReferenceNumber(TestSupport.genRandomString("CARRIER_REFERENCE_"));
        confirm.setInttraReference(null);

        BookingResult result2 = bookingService.confirm(actor, confirm, new MetaData());
        Assert.assertTrue(result2.getBooking().getLatestCarrierBookingDetail().getEnrichedAttributes().isBookingWithMigratedParties());

    }
    
    /**
     * /////////////////////////////////////////////////////////////////////////////////////
     * Following API Submitter (MultiLocation Entity use case) tests uses the following 
     * NetworkParticipant hierarchy structure 
     * 
     *  Hierarchy relationship for API Submitter Party use case for Multi-location entities 
     *  Global Parent Company 999997    Forwarder   NPID 1411   
     *         Child Company1 999994    Forwarder   NPID 1414   GlobalParentId 1411
     *         Child Company1 999995    Forwarder   NPID 1413   GlobalParentId 1411
     *         Child Company1 999996    Forwarder   NPID 1412   GlobalParentId 1411
     *         Child Company1 999999    Shipper     NPID 1409   GlobalParentId 1411
     *         
     *  Unrelated Company 999998 (Shipper) NPID 1410, 909094 (Shipper) NPID 1423 
     *  
     *  Another parent child hierarchy 
     *  Global Parent Company 802441    Shipper   NPID 200   
     *         Child Company1 802442    Forwarder NPID 201   GlobalParentId 200
     *         Child Company1 666666    Shipper   NPID 1426  GlobalParentId 200
     *         
     *  request.json has Carrier party 888999, Booker party 999999, Shipper party 999999
     */
    
    @Test(groups = {"integration"}, 
        expectedExceptions = AuthorizationException.class, 
        expectedExceptionsMessageRegExp = "API Submitter party '.*' is not configured or authorized to submit a booking transaction.")
    public void testAPISubmitterNotRelatedToBookingParties() throws Exception{

        User submitterParty = TestSupport.genRandomUser(909094, "BOOKING_RAC");    
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        request.setChannel(Channel.API);
    
        BookingService bookingService = newBookingService();  
        // make a booking request 
        bookingService.request(submitterParty, request, null);
    }
    
    @Test(groups = {"integration"})
    public void testAPISubmitterIsSiblingToBookingParties() throws Exception{
        User submitterParty = TestSupport.genRandomUser(999994, "BOOKING_RAC");
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        request.setChannel(Channel.API);
        
        BookingService bookingService = newBookingService();
        BookingResult result = bookingService.request(submitterParty, request, null);
        
        verifyRequested(bookingService, submitterParty, request, result, Channel.API);
    
        assertThat(result.getBooking().getBookerId()).isNotNull();
        assertThat(result.getBooking().getBookerId()).isEqualTo(request.getBookerId());
        assertThat(result.getBooking().getShipperId()).isNotNull();
        assertThat(result.getBooking().getShipperId()).isEqualTo(request.getShipperId());
    }
    
    @Test(groups = {"integration"})
    public void testAPISubmitterIsParentToBookingParties() throws Exception{
        User submitterParty = TestSupport.genRandomUser(999997, "BOOKING_RAC");
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        request.setChannel(Channel.API);
        
        BookingService bookingService = newBookingService();
        BookingResult result = bookingService.request(submitterParty, request, null);
        
        verifyRequested(bookingService, submitterParty, request, result, Channel.API);
        
        assertThat(result.getBooking().getBookerId()).isNotNull();
        assertThat(result.getBooking().getBookerId()).isEqualTo(request.getBookerId());
        assertThat(result.getBooking().getShipperId()).isNotNull();
        assertThat(result.getBooking().getShipperId()).isEqualTo(request.getShipperId());
    }
    
    @Test(groups = {"integration"})
    public void testAPISubmitterSameAsBookerParty() throws Exception{
        User submitterParty = TestSupport.genRandomUser(999999, "BOOKING_RAC");
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        request.setChannel(Channel.API);
        
        BookingService bookingService = newBookingService();
        BookingResult result = bookingService.request(submitterParty, request, null);
        
        verifyRequested(bookingService, submitterParty, request, result, Channel.API);
        
        assertThat(result.getBooking().getBookerId()).isNotNull();
        assertThat(result.getBooking().getBookerId()).isEqualTo(request.getBookerId());
        assertThat(result.getBooking().getShipperId()).isNotNull();
        assertThat(result.getBooking().getShipperId()).isEqualTo(request.getShipperId());
    }
    
    @Test(groups = {"integration"})
    public void testAPISubmitterIsChildToShipperParty() throws Exception{
        User submitterParty = TestSupport.genRandomUser(999994, "BOOKING_RAC");
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        request.setChannel(Channel.API);
        
        request.setParties(CollectionSupport.list(
            TransactionParty.builder()
            .partyRole(PartyRole.Booker.name())
            .partyINTTRACompanyId("999999").build(),
            TransactionParty.builder()
                .partyRole(PartyRole.Shipper.name())
                .partyINTTRACompanyId("999997").build(),
            TransactionParty.builder()
                .partyRole(PartyRole.Carrier.name())
                .partyINTTRACompanyId("888999").build()));
        
        BookingService bookingService = newBookingService();
        BookingResult result = bookingService.request(submitterParty, request, null);
        
        verifyRequested(bookingService, submitterParty, request, result, Channel.API);
        
        assertThat(result.getBooking().getBookerId()).isNotNull();
        assertThat(result.getBooking().getBookerId()).isEqualTo(request.getBookerId());
        assertThat(result.getBooking().getShipperId()).isNotNull();
        assertThat(result.getBooking().getShipperId()).isEqualTo(request.getShipperId());
    }
    
    @Test(groups = {"integration"},
        expectedExceptions = AuthorizationException.class,
        expectedExceptionsMessageRegExp = "API Submitter party '.*' is not configured or authorized to submit a booking transaction.")
    public void testAPISubmitterIsParentOfAnotherHierarchy() throws Exception{

        User submitterParty = TestSupport.genRandomUser(802442, "BOOKING_RAC");
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        request.setChannel(Channel.API);
        
        BookingService bookingService = newBookingService();
        BookingResult result = bookingService.request(submitterParty, request, null);
        
        verifyRequested(bookingService, submitterParty, request, result, Channel.API);
        
        assertThat(result.getBooking().getBookerId()).isNotNull();
        assertThat(result.getBooking().getBookerId()).isEqualTo(request.getBookerId());
        assertThat(result.getBooking().getShipperId()).isNotNull();
        assertThat(result.getBooking().getShipperId()).isEqualTo(request.getShipperId());
    }
    
    @Test(groups = {"integration"},
        expectedExceptions = AuthorizationException.class,
        expectedExceptionsMessageRegExp = "API Submitter party '.*' is not configured or authorized to submit a booking transaction.")
    public void testAPISubmitterIsSiblingOfAnotherHierarchy() throws Exception{

        User submitterParty = TestSupport.genRandomUser(802441, "BOOKING_RAC");
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        request.setChannel(Channel.API);
        
        BookingService bookingService = newBookingService();
        BookingResult result = bookingService.request(submitterParty, request, null);
        
        verifyRequested(bookingService, submitterParty, request, result, Channel.API);
        
        assertThat(result.getBooking().getBookerId()).isNotNull();
        assertThat(result.getBooking().getBookerId()).isEqualTo(request.getBookerId());
        assertThat(result.getBooking().getShipperId()).isNotNull();
        assertThat(result.getBooking().getShipperId()).isEqualTo(request.getShipperId());
    }
    
    /////////////////////////////////////////////////////////////////////////////
    // Submitter Party - Amend and Cancel 
    /////////////////////////////////////////////////////////////////////////////
    @Test (groups = {"integration"}, 
        expectedExceptions = AuthorizationException.class, 
        expectedExceptionsMessageRegExp = ".* is not authorized to cancel this booking.")
    public void testAPIsubmitterParty_NotRelated_WithBookingParties_CancelBooking() throws Exception{
        
        User booker = TestSupport.genRandomUser(999999,  "BOOKING_RAC");    
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);    
        
        BookingService bookingService = newBookingService();    
        request.setChannel(Channel.API);    
        BookingResult result = bookingService.request(booker, request, null);    
        
        User carrier = TestSupport.genRandomUser(888999, "BOOKING_CPD");    
        ConfirmPendingMessage acknowledge =
            TestSupport.getBookingContractFromResource("acknowledge.json", ConfirmPendingMessage.class);
        acknowledge.setInttraReference(result.getBooking().getInttraReferenceNumber());    
        acknowledge.setChannel(Channel.WEB);    
        BookingResult pending = bookingService.pending(carrier, acknowledge, null);    
        verifyAcknowleged(bookingService, booker, request, acknowledge, pending);
    
        User apiSubmitter = TestSupport.genRandomUser(802441,  "BOOKING_RAC");
        CancelMessage cancel = TestSupport.getBookingContractFromResource("cancel.json", CancelMessage.class);
        cancel.setInttraReference(result.getBooking().getInttraReferenceNumber());    
        cancel.setChannel(Channel.API);
        // API submitter now submits the cancel request 
        bookingService.cancel(apiSubmitter, cancel, null);
    }
    
    @Test(groups = {"integration"})
    public void testAPIsubmitterParty_Related_WithBookingParties_CancelBooking() throws Exception{
        
        User booker = TestSupport.genRandomUser(999999,  "BOOKING_RAC");
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
        
        BookingService bookingService = newBookingService();
        request.setChannel(Channel.API);
        BookingResult result = bookingService.request(booker, request, null);
        
        User carrier = TestSupport.genRandomUser(888999, "BOOKING_CPD");
        ConfirmPendingMessage acknowledge =
            TestSupport.getBookingContractFromResource("acknowledge.json", ConfirmPendingMessage.class);
        acknowledge.setInttraReference(result.getBooking().getInttraReferenceNumber());
        acknowledge.setChannel(Channel.WEB);
        BookingResult pending = bookingService.pending(carrier, acknowledge, null);
        verifyAcknowleged(bookingService, booker, request, acknowledge, pending);
        
        User apiSubmitter = TestSupport.genRandomUser(999997,  "BOOKING_RAC");
        CancelMessage cancel = TestSupport.getBookingContractFromResource("cancel.json", CancelMessage.class);
        cancel.setInttraReference(result.getBooking().getInttraReferenceNumber());
        cancel.setChannel(Channel.API);
        // API submitter now submits the cancel request 
        BookingResult result2 = bookingService.cancel(apiSubmitter, cancel, null);
        
        verifyCancelled(bookingService, booker, request, cancel, result2, Channel.API);
    }
    
    @Test(groups = {"integration"})
    public void testEmptyStringInContactArrays() throws Exception {
        User booker = TestSupport.genRandomUser(999999,  "BOOKING_RAC");
        BookingRequestContract request = TestSupport.getBookingContractFromResource("request.json", BookingRequestContract.class);
    
        BookingService bookingService = newBookingService();
        request.setChannel(Channel.API);
        // set contact arrays to Empty Strings 
        updateContacts(request);
        addNonCodedPartyContact(request);
        BookingResult result = bookingService.request(booker, request, null);
        verifyRequested(bookingService, booker, request, result, Channel.API);
    }
    
    private void updateContacts(BookingRequestContract contract) {
        contract.getTransactionParties().stream()
            .forEach(elem -> {
                List<Contact> contacts = elem.getContacts();
                if(contacts != null && !contacts.isEmpty()) {
                    contacts.forEach(contact -> {
                        contact.setPhones(Arrays.asList(""));
                        contact.setFaxes(Arrays.asList(""));
                        // at least one of contact phone, email or fax needs to be present for IC 
                        // at least one of contact email needs to be present for NC
                    });
                }
            });
    }
    
    private void addNonCodedPartyContact(BookingRequestContract contract) {
        Contact icContact = Contact.builder()
            .contactType(ContactType.InformationContact)
            .name("Non-Coded InformationContact")
            .emails(Arrays.asList("ICEmail@e2open.com"))
            .faxes(Arrays.asList(""))
            .phones(Arrays.asList(""))
            .build();
        Contact ncContact = Contact.builder()
            .contactType(ContactType.NotificationContact)
            .name("Non-Coded NotificationContact")
            .emails(Arrays.asList("NCEmail@e2open.com"))
            .faxes(Arrays.asList(""))
            .phones(Arrays.asList(""))
            .build();
        TransactionParty nonCodedParty = TransactionParty.builder()
            .partyRole(PartyRole.MessageRecipient.toString())
            .partyName1("Non-Coded party")
            .contacts(Arrays.asList(icContact, ncContact))
            .build();               
         contract.addTransactionParty(nonCodedParty);   
    }

    @Test(groups = { "integration" })
    public void testRequestWithCBViaEdiChannel() throws Exception {

        Client booker = TestSupport.genRandomClient(999999);

        BookingRequestContract request = TestSupport.getBookingContractFromResource("request_cb.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        request.setChannel(Channel.EDI);
        request.setShipmentId(TestSupport.genRandomString("Ship",25));
        BookingResult res = bookingService.request(booker, request, null);

        verifyRequested(bookingService, booker, request, res, Channel.EDI);

        Assert.assertNotNull(res.getBooking().getBookerId());
        Assert.assertEquals(res.getBooking().getBookerId(), request.getBookerId());
        Assert.assertNotNull(res.getBooking().getCarrierId());
        Assert.assertEquals(res.getBooking().getCarrierId(), request.getCarrierId());
        Assert.assertNotNull(res.getBooking().getShipperId());
        Assert.assertEquals(res.getBooking().getShipperId(), request.getShipperId());
        Assert.assertNotNull(res.getBooking().calcAllHeaderParties());
        Assert.assertNotNull(res.getBooking().calcAllHeaderParties().
                stream().filter(p->p.getPartyRole().equalsIgnoreCase(PartyRole.CustomsBroker.toString())).findAny().orElse(null));
        Assert.assertEquals(res.getBooking().calcAllHeaderParties().
                stream().filter(p->p.getPartyRole().equalsIgnoreCase(PartyRole.CustomsBroker.toString())).findAny().get().getPartyINTTRACompanyId(),request.getPartyID(PartyRole.CustomsBroker));

    }
}

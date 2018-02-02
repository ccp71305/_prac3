package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.model.request.artifacts.BRTransactionParty;
import com.inttra.mercury.booking.model.request.types.BRTransactionPartyRole;
import com.inttra.mercury.booking.resources.BookingView;
import java.util.List;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingConfirmContract;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;

public class BookingServiceIntegrationTest extends AbstractIntegrationTest {

    private BookingService newBookingService() {
        return getInstance(BookingService.class);
    }

    private void verifyRequested(BookingService bs, Contract contract, BookingResult res)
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

        BookingDetailDao bookingDetailDao = bs.getBookingDetailDao();
        List<BookingDetail> details = bookingDetailDao.findByBookingId(booking.getBookingId());

        Assert.assertNotNull(details);
        Assert.assertTrue(details.size() == 1);

        BookingDetail detail = details.get(0);
        Assert.assertNotNull(detail.getBookingId());
        Assert.assertEquals(detail.getBookingId(), booking.getBookingId());
        Assert.assertEquals(detail.getPayload(), contract);
        Assert.assertNotNull(detail.getExpiresOn());
        Assert.assertEquals(detail.getExpiresOn(), booking.getExpiresOn());
        Assert.assertNotNull(detail.getAudit());
    }

    @Test(groups = {"integration"})
    public void testRequest() throws Exception {

        InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999999);

        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        BookingResult res = bookingService.request(booker, request);

        verifyRequested(bookingService, request, res);

        Assert.assertNotNull(res.getBooking().getBookerId());
        Assert.assertEquals(res.getBooking().getBookerId(), request.getBookerId());
        Assert.assertNotNull(res.getBooking().getCarrierId());
        Assert.assertEquals(res.getBooking().getCarrierId(), request.getCarrierId());
    }

    @Test(groups = {"integration"})
    public void testFindBooking() throws Exception {

        InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999999);

        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        BookingResult bookingResult = bookingService.request(booker, request);
        verifyRequested(bookingService, request, bookingResult);


        String inttraReference = bookingResult.getBooking().getBookingId();
        BookingView resultView = bookingService.getBooking(booker,inttraReference);

        Assert.assertNotNull(resultView);
        Assert.assertNotNull(resultView.getBooking());
        Assert.assertEquals(resultView.getBooking(),bookingResult.getBooking());



    }


    @Test(groups = {"integration"})
    public void testMultipleRequestSameBooker_DiffShipmentId() throws Exception {

        InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999999);

        // Create bookingrequest with ShipmentID
        BookingRequestContract request1 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        String shipmentID = TestSupport.genRandomString("SHIPMENTID_");
        request1.setShipmentId(shipmentID);

        BookingService bookingService = newBookingService();
        BookingResult res = bookingService.request(booker, request1);

        verifyRequested(bookingService, request1, res);
        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(),BookingDisposition.APPLIED);
        Assert.assertNotNull(res.getBooking());
        Assert.assertNotNull(res.getBooking().getDetails());
        Assert.assertNotNull(res.getBooking().getDetails().get(0));
        Assert.assertEquals(res.getBooking().getDetails().get(0).getShipmentId(),shipmentID);

        shipmentID = TestSupport.genRandomString("SHIPMENTID_");
        BookingRequestContract request2 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        request2.setShipmentId(shipmentID);
        res = bookingService.request(booker, request2);

        verifyRequested(bookingService, request2, res);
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

        InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999999);

        // Create bookingrequest with ShipmentID
        BookingRequestContract request1 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        String shipmentID = TestSupport.genRandomString("SHIPMENTID_");
        request1.setShipmentId(shipmentID);

        BookingService bookingService = newBookingService();
        BookingResult res = bookingService.request(booker, request1);

        verifyRequested(bookingService, request1, res);
        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(),BookingDisposition.APPLIED);
        Assert.assertNotNull(res.getBooking());
        Assert.assertNotNull(res.getBooking().getDetails());
        Assert.assertNotNull(res.getBooking().getDetails().get(0));
        Assert.assertEquals(res.getBooking().getDetails().get(0).getShipmentId(),shipmentID);


        // Send a cancellation request.
        BookingRequestContract cancelRequest = request1;
        cancelRequest.setShipmentId(shipmentID);
        cancelRequest.setCarrierReferenceNumber(res.getBooking().getCarrierReferenceNumber());
        cancelRequest.setBookingState(BookingRequestStateType.BookingCancellation);

        res = bookingService.cancel(booker, request1);
        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(),BookingDisposition.APPLIED);
        Assert.assertNotNull(res.getBooking());
        Assert.assertNotNull(res.getBooking().getDetails());
        Assert.assertNotNull(res.getBooking().getDetails().get(0));
        Assert.assertEquals(res.getBooking().getDetails().get(0).getShipmentId(),shipmentID);

        // Send the first request again. This should be accepted.
        request1 = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        request1.setShipmentId(shipmentID);
        res = bookingService.request(booker, request1);
        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(),BookingDisposition.APPLIED);
        Assert.assertNotNull(res.getBooking());
        Assert.assertNotNull(res.getBooking().getDetails());
        Assert.assertNotNull(res.getBooking().getDetails().get(0));
        Assert.assertEquals(res.getBooking().getDetails().get(0).getShipmentId(),shipmentID);


    }

    @Test(groups = {"integration"})
    public void testRequestWithCarrierScac() throws Exception {

        InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999999);

        BookingRequestContract request =
            TestSupport.getJsonResource("request_scac.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        BookingResult res = bookingService.request(booker, request);

        verifyRequested(bookingService, request, res);

        Assert.assertNotNull(res.getBooking().getBookerId());
        Assert.assertEquals(res.getBooking().getBookerId(), request.getBookerId());
        Assert.assertNotNull(res.getBooking().getCarrierId());
        Assert.assertEquals(res.getBooking().getCarrierId(), "888999");
    }

    @Test(groups = {"integration"})
    public void testRequestWithBookerAlias() throws Exception {

        InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999999);

        BookingRequestContract request =
            TestSupport.getJsonResource("request_alias.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        BookingResult res = bookingService.request(booker, request);

        verifyRequested(bookingService, request, res);

        Assert.assertEquals(res.getBooking().getBookerId(), "999999");
        Assert.assertEquals(res.getBooking().getCarrierId(), "888999");
    }

    @Test(groups = {"integration"}, enabled = false)
    public void testRequestWithBookerAliasAndCarrierScac() throws Exception {

        InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999999);

        BookingRequestContract request =
            TestSupport.getJsonResource("request_alias_scac.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        BookingResult res = bookingService.request(booker, request);

        verifyRequested(bookingService, request, res);

        Assert.assertNotNull(res.getBooking().getBookerId());
        Assert.assertEquals(res.getBooking().getBookerId(), "999999");
        Assert.assertNotNull(res.getBooking().getCarrierId());
        Assert.assertEquals(res.getBooking().getCarrierId(), "888999");
    }

    private void verifyAcknowleged(
        BookingService bookingService, Contract request, Contract acknowledge, BookingResult res)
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

        BookingDetailDao bookingDetailDao = bookingService.getBookingDetailDao();
        List<BookingDetail> details = bookingDetailDao.findByBookingId(booking.getBookingId());

        Assert.assertNotNull(details);
        Assert.assertTrue(details.size() == 2);

        int last = details.size() - 1;
        BookingDetail detail = details.get(last);
        Assert.assertNotNull(detail.getBookingId());
        Assert.assertEquals(detail.getBookingId(), booking.getBookingId());
        Assert.assertEquals(detail.getPayload(), acknowledge);
    }

    @Test(groups = { "integration" })
    public void testRequestAcknowledge() throws Exception {

        InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999999);

        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        BookingResult res0 = bookingService.request(booker, request);

        InttraPrincipal carrier = Mockito.mock(InttraPrincipal.class);
        Mockito.when(carrier.getCompanyId()).thenReturn(888999);

        BookingConfirmContract acknowledge =
            TestSupport.getJsonResource("acknowledge.json", BookingConfirmContract.class);
        acknowledge.setInttraReference(res0.getBooking().getBookingId());

        BookingResult res1 = bookingService.pending(carrier, acknowledge);

        verifyAcknowleged(bookingService, request, acknowledge, res1);
    }

    @Test(groups = { "integration"}, enabled = false) // XXX FIXME when this is implemented again
    public void testRequestAcknowledgeWithCarrierReferenceNumber() throws Exception {

        InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999999);

        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        BookingResult res0 = bookingService.request(booker, request);
        
        InttraPrincipal carrier = Mockito.mock(InttraPrincipal.class);
        Mockito.when(carrier.getCompanyId()).thenReturn(888999);

        BookingConfirmContract acknowledge =
            TestSupport.getJsonResource(
                "acknowledge_carrier_reference_num.json", BookingConfirmContract.class);
        acknowledge.setInttraReference(res0.getBooking().getBookingId());

        BookingResult res1 = bookingService.pending(carrier, acknowledge);

        verifyAcknowleged(bookingService, request, acknowledge, res1);

        Assert.assertNotNull(res1.getBooking());
        Assert.assertNotNull(res1.getBooking().getCarrierReferenceNumber());
        Assert.assertEquals(res1.getBooking().getCarrierReferenceNumber(), "800000-123456");
    }

    @Test(groups = { "integration" })
    public void testRequestAcknowledgeCancel() throws Exception {

        InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999999);

        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        BookingResult res0 = bookingService.request(booker, request);

        InttraPrincipal carrier = Mockito.mock(InttraPrincipal.class);
        Mockito.when(carrier.getCompanyId()).thenReturn(888999);

        BookingConfirmContract acknowledge =
            TestSupport.getJsonResource("acknowledge.json", BookingConfirmContract.class);
        acknowledge.setInttraReference(res0.getBooking().getBookingId());

        BookingResult res1 = bookingService.pending(carrier, acknowledge);

        verifyAcknowleged(bookingService, request, acknowledge, res1);

        BookingRequestContract cancel = TestSupport.getJsonResource("cancel.json", BookingRequestContract.class);
        cancel.setInttraReference(res0.getBooking().getBookingId());

        BookingResult res2 = bookingService.cancel(booker, cancel);

        verifyCancelled(bookingService, request, cancel, res2);
    }

    private void verifyCancelled(
        BookingService bookingService, Contract request, Contract cancel, BookingResult res)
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

        BookingDetailDao bookingDetailDao = bookingService.getBookingDetailDao();
        List<BookingDetail> details = bookingDetailDao.findByBookingId(booking.getBookingId());

        Assert.assertNotNull(details);
        Assert.assertTrue(details.size() == 3);

        int last = details.size() - 1;
        BookingDetail detail = details.get(last);
        Assert.assertNotNull(detail.getBookingId());
        Assert.assertEquals(detail.getBookingId(), booking.getBookingId());
        Assert.assertEquals(detail.getPayload(), cancel);
    }
    
    @Test(groups = { "integration" })
    public void testRequestAcknowledgeAmend() throws Exception {

        InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999999);

        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        BookingResult res0 = bookingService.request(booker, request);

        InttraPrincipal carrier = Mockito.mock(InttraPrincipal.class);
        Mockito.when(carrier.getCompanyId()).thenReturn(888999);

        BookingConfirmContract acknowledge =
            TestSupport.getJsonResource("acknowledge.json", BookingConfirmContract.class);
        acknowledge.setInttraReference(res0.getBooking().getBookingId());

        BookingResult res1 = bookingService.pending(carrier, acknowledge);

        verifyAcknowleged(bookingService, request, acknowledge, res1);

        BookingRequestContract amend = TestSupport.getJsonResource("amend.json", BookingRequestContract.class);
        amend.setInttraReference(res0.getBooking().getBookingId());

        BookingResult res2 = bookingService.amend(booker, amend);

        verifyAmended(bookingService, request, amend, res2);
    }
    
    private void verifyAmended(
            BookingService bookingService, Contract request, Contract amend, BookingResult res)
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

    	InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999994);

        BookingRequestContract request = TestSupport.getJsonResource("request_child.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        BookingResult res0 = bookingService.request(booker, request);

        InttraPrincipal carrier = Mockito.mock(InttraPrincipal.class);
        Mockito.when(carrier.getCompanyId()).thenReturn(888999);

        BookingConfirmContract acknowledge =
            TestSupport.getJsonResource("acknowledge_child.json", BookingConfirmContract.class);
        acknowledge.setInttraReference(res0.getBooking().getBookingId());

        BookingResult res1 = bookingService.pending(carrier, acknowledge);

        verifyAcknowleged(bookingService, request, acknowledge, res1);

        InttraPrincipal bookerParent = Mockito.mock(InttraPrincipal.class);
        Mockito.when(bookerParent.getCompanyId()).thenReturn(999997);

        BookingRequestContract amend = TestSupport.getJsonResource("amend_child.json", BookingRequestContract.class);
        amend.setInttraReference(res0.getBooking().getBookingId());

        BookingResult res2 = bookingService.amend(bookerParent, amend);

        verifyAmended(bookingService, request, amend, res2);
    }
    
    @Test(groups = { "integration"})
    public void testChildRequestParentCancel() throws Exception {
    	
    	InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999994);

        BookingRequestContract request = TestSupport.getJsonResource("request_child.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        BookingResult res0 = bookingService.request(booker, request);

        InttraPrincipal carrier = Mockito.mock(InttraPrincipal.class);
        Mockito.when(carrier.getCompanyId()).thenReturn(888999);

        BookingConfirmContract acknowledge =
            TestSupport.getJsonResource("acknowledge_child.json", BookingConfirmContract.class);
        acknowledge.setInttraReference(res0.getBooking().getBookingId());

        BookingResult res1 = bookingService.pending(carrier, acknowledge);

        verifyAcknowleged(bookingService, request, acknowledge, res1);

        InttraPrincipal bookerParent = Mockito.mock(InttraPrincipal.class);
        Mockito.when(bookerParent.getCompanyId()).thenReturn(999997);

        BookingRequestContract cancel = TestSupport.getJsonResource("cancel_child.json", BookingRequestContract.class);
        cancel.setInttraReference(res0.getBooking().getBookingId());

        BookingResult res2 = bookingService.cancel(bookerParent, cancel);

        verifyCancelled(bookingService, request, cancel, res2);
    }

    @Test(groups = { "integration" })
    public void testAuthorizedAmend() throws Exception {

        InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999994);

        BookingRequestContract request = TestSupport.getJsonResource("request_child.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        BookingResult res0 = bookingService.request(booker, request);

        InttraPrincipal carrier = Mockito.mock(InttraPrincipal.class);
        Mockito.when(carrier.getCompanyId()).thenReturn(888999);

        BookingConfirmContract acknowledge =
                TestSupport.getJsonResource("acknowledge_child.json", BookingConfirmContract.class);
        acknowledge.setInttraReference(res0.getBooking().getBookingId());

        BookingResult res1 = bookingService.pending(carrier, acknowledge);

        verifyAcknowleged(bookingService, request, acknowledge, res1);

        InttraPrincipal bookerParent = Mockito.mock(InttraPrincipal.class);
        Mockito.when(bookerParent.getCompanyId()).thenReturn(999993);

        BookingRequestContract amend = TestSupport.getJsonResource("amend_child.json", BookingRequestContract.class);
        amend.setInttraReference(res0.getBooking().getBookingId());

        bookingService.amend(bookerParent, amend);

    }
    
    @Test(groups = { "integration" }, expectedExceptions = SecurityException.class, expectedExceptionsMessageRegExp = ".* is not authorized to amend this booking\\.")
    public void testUnauthorizedAmend() throws Exception {

    	InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999994);

        BookingRequestContract request = TestSupport.getJsonResource("request_child.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        BookingResult res0 = bookingService.request(booker, request);

        InttraPrincipal carrier = Mockito.mock(InttraPrincipal.class);
        Mockito.when(carrier.getCompanyId()).thenReturn(888999);

        BookingConfirmContract acknowledge =
            TestSupport.getJsonResource("acknowledge_child.json", BookingConfirmContract.class);
        acknowledge.setInttraReference(res0.getBooking().getBookingId());

        BookingResult res1 = bookingService.pending(carrier, acknowledge);

        verifyAcknowleged(bookingService, request, acknowledge, res1);

        InttraPrincipal bookerParent = Mockito.mock(InttraPrincipal.class);
        Mockito.when(bookerParent.getCompanyId()).thenReturn(999996);

        BookingRequestContract amend = TestSupport.getJsonResource("amend_child.json", BookingRequestContract.class);
        amend.setInttraReference(res0.getBooking().getBookingId());

        bookingService.amend(bookerParent, amend);

    }
    
    @Test(groups = { "integration" }, expectedExceptions = SecurityException.class, expectedExceptionsMessageRegExp = ".* is not authorized to cancel this booking\\.")
    public void testUnauthorizedCancel() throws Exception {

    	InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999994);

        BookingRequestContract request = TestSupport.getJsonResource("request_child.json", BookingRequestContract.class);

        BookingService bookingService = newBookingService();

        BookingResult res0 = bookingService.request(booker, request);

        InttraPrincipal carrier = Mockito.mock(InttraPrincipal.class);
        Mockito.when(carrier.getCompanyId()).thenReturn(888999);

        BookingConfirmContract acknowledge =
            TestSupport.getJsonResource("acknowledge_child.json", BookingConfirmContract.class);
        acknowledge.setInttraReference(res0.getBooking().getBookingId());

        BookingResult res1 = bookingService.pending(carrier, acknowledge);

        verifyAcknowleged(bookingService, request, acknowledge, res1);

        InttraPrincipal bookerParent = Mockito.mock(InttraPrincipal.class);
        Mockito.when(bookerParent.getCompanyId()).thenReturn(999996);

        BookingRequestContract cancel = TestSupport.getJsonResource("cancel_child.json", BookingRequestContract.class);
        cancel.setInttraReference(res0.getBooking().getBookingId());

        bookingService.cancel(bookerParent, cancel);
        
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
        testRequestResponse("request.json","decline.json");
    }


    private void testRequestResponse(String bookingRequestFileName, String bookingConfirmFileName) throws Exception{
        InttraPrincipal booker = Mockito.mock(InttraPrincipal.class);
        Mockito.when(booker.getCompanyId()).thenReturn(999999);

        BookingRequestContract request = TestSupport.getJsonResource(bookingRequestFileName, BookingRequestContract.class);

        BookingService bookingService = newBookingService();
        BookingResult res = bookingService.request(booker, request);
        verifyRequested(bookingService, request, res);

        Assert.assertNotNull(res.getBooking());
        Assert.assertNotNull(res.getBooking().getBookingId());
        Assert.assertNotNull(res.getBooking().getBookerId());
        Assert.assertEquals(res.getBooking().getBookerId(), request.getBookerId());
        Assert.assertNotNull(res.getBooking().getCarrierId());
        Assert.assertEquals(res.getBooking().getCarrierId(), request.getCarrierId());

        BookingConfirmContract confirm = TestSupport.getJsonResource(bookingConfirmFileName, BookingConfirmContract.class);
        confirm.setInttraReference(res.getBooking().getBookingId());

        BookingResult confirmResult = bookingService.confirm(booker,confirm);

        Assert.assertNotNull(confirmResult.getBooking());
        Assert.assertNotNull(confirmResult.getBooking().getBookingId());
        Assert.assertNotNull(confirmResult.getBooking().getBookerId());
        Assert.assertEquals(confirmResult.getBooking().getBookerId(), request.getBookerId());
        Assert.assertNotNull(confirmResult.getBooking().getCarrierId());
        Assert.assertEquals(confirmResult.getBooking().getCarrierId(), request.getCarrierId());
    }

}

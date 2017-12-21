package com.inttra.mercury.booking.service;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

import com.inttra.mercury.booking.model.*;
import org.junit.Ignore;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.dao.BookingDetailDao;

public class BookingServiceIntegrationTest extends AbstractIntegrationTest {

  private BookingService newBookingService() {
    return getInstance(BookingService.class);
  }

  private void verifyRequested(BookingService bs, Contract contract, BookingResult res)
      throws Exception {

    Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);

    BookingDao bookingDao = bs.getBookingDao();
    Optional<Booking> ob = bookingDao.findOne(res.getBooking().getBookingId());

    Assert.assertNotNull(ob);
    Assert.assertTrue(ob.isPresent());

    Booking booking = ob.get();
    Assert.assertNotNull(booking.getBookingId());
    Assert.assertNotNull(booking.getBookerId());
    Assert.assertNotNull(booking.getCarrierId());
    Assert.assertEquals(booking.getState(), BookingState.REQUEST);
    Assert.assertNotNull(booking.getExpiresOn());
    Assert.assertNotNull(booking.getAudit());

    BookingDetailDao bookingDetailDao = bs.getBookingDetailDao();
    List<BookingDetail> details = bookingDetailDao.findByBookingId(ob.get().getBookingId());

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

    Principal actor = Mockito.mock(Principal.class);

    Contract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);

    BookingService bookingService = newBookingService();

    BookingResult res = bookingService.handle(actor, request);

    verifyRequested(bookingService, request, res);

    Assert.assertNotNull(res.getBooking().getBookerId());
    Assert.assertEquals(res.getBooking().getBookerId(), request.getBookerId());
    Assert.assertNotNull(res.getBooking().getCarrierId());
    Assert.assertEquals(res.getBooking().getCarrierId(), request.getCarrierId());
  }

  @Test(groups = {"integration"})
  public void testRequestWithCarrierScac() throws Exception {

    Principal actor = Mockito.mock(Principal.class);

    Contract request =
        TestSupport.getJsonResource("request_scac.json", BookingRequestContract.class);

    BookingService bookingService = newBookingService();

    BookingResult res = bookingService.handle(actor, request);

    verifyRequested(bookingService, request, res);

    Assert.assertNotNull(res.getBooking().getBookerId());
    Assert.assertEquals(res.getBooking().getBookerId(), request.getBookerId());
    Assert.assertNotNull(res.getBooking().getCarrierId());
    Assert.assertEquals(res.getBooking().getCarrierId(), "800000");
  }

  @Test(groups = {"integration"})
  public void testRequestWithSubmitterAlias() throws Exception {

    Principal actor = Mockito.mock(Principal.class);

    Contract request =
        TestSupport.getJsonResource("request_alias.json", BookingRequestContract.class);

    BookingService bookingService = newBookingService();

    BookingResult res = bookingService.handle(actor, request);

    verifyRequested(bookingService, request, res);

    Assert.assertEquals(res.getBooking().getBookerId(), "802435");
    Assert.assertEquals(res.getBooking().getCarrierId(), "800000");
  }

  @Test(groups = {"integration"})
  public void testRequestWithSubmitterAliasAndCarrierScac() throws Exception {

    Principal actor = Mockito.mock(Principal.class);

    Contract request =
        TestSupport.getJsonResource("request_alias_scac.json", BookingRequestContract.class);

    BookingService bookingService = newBookingService();

    BookingResult res = bookingService.handle(actor, request);

    verifyRequested(bookingService, request, res);

    Assert.assertNotNull(res.getBooking().getBookerId());
    Assert.assertEquals(res.getBooking().getBookerId(), "802435");
    Assert.assertNotNull(res.getBooking().getCarrierId());
    Assert.assertEquals(res.getBooking().getCarrierId(), "800000");
  }

  private void verifyAcknowleged(
      BookingService bookingService, Contract request, Contract acknowledge, BookingResult res)
      throws Exception {

    Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);

    BookingDao bookingDao = bookingService.getBookingDao();
    Optional<Booking> ob = bookingDao.findOne(res.getBooking().getBookingId());

    Assert.assertNotNull(ob);
    Assert.assertTrue(ob.isPresent());

    Booking booking = ob.get();
    Assert.assertNotNull(booking.getBookingId());
    Assert.assertNotNull(booking.getBookerId());
    Assert.assertEquals(booking.getBookerId(), request.getBookerId());
    Assert.assertNotNull(booking.getCarrierId());
    Assert.assertEquals(booking.getCarrierId(), request.getCarrierId());
    Assert.assertNotNull(booking.getState());
    Assert.assertEquals(booking.getState(), BookingState.PENDING);

    BookingDetailDao bookingDetailDao = bookingService.getBookingDetailDao();
    List<BookingDetail> details = bookingDetailDao.findByBookingId(ob.get().getBookingId());

    Assert.assertNotNull(details);
    Assert.assertTrue(details.size() == 2);

    int last = details.size() - 1;
    BookingDetail detail = details.get(last);
    Assert.assertNotNull(detail.getBookingId());
    Assert.assertEquals(detail.getBookingId(), booking.getBookingId());
    Assert.assertEquals(detail.getPayload(), acknowledge);
  }

  @Test(groups = {"integration"})
  public void testRequestAcknowledge() throws Exception {

    Principal actor = Mockito.mock(Principal.class);

    Contract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);

    BookingService bookingService = newBookingService();

    BookingResult res0 = bookingService.handle(actor, request);

    Contract acknowledge =
        TestSupport.getJsonResource("acknowledge.json", BookingConfirmContract.class);
    acknowledge.setBookingId(res0.getBooking().getBookingId());

    BookingResult res1 = bookingService.handle(actor, acknowledge);

    verifyAcknowleged(bookingService, request, acknowledge, res1);
  }

  @Test(groups = {"integration"})
  public void testRequestAcknowledgeWithCarrierReferenceNumber() throws Exception {

    Principal actor = Mockito.mock(Principal.class);

    Contract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);

    BookingService bookingService = newBookingService();

    BookingResult res0 = bookingService.handle(actor, request);

    Contract acknowledge =
        TestSupport.getJsonResource(
            "acknowledge_carrier_reference_num.json", BookingConfirmContract.class);
    acknowledge.setBookingId(res0.getBooking().getBookingId());

    BookingResult res1 = bookingService.handle(actor, acknowledge);

    verifyAcknowleged(bookingService, request, acknowledge, res1);

    Assert.assertNotNull(res1.getBooking());
    Assert.assertNotNull(res1.getBooking().getCarrierReferenceNumber());
    Assert.assertEquals(res1.getBooking().getCarrierReferenceNumber(), "800000-123456");
  }

  @Test(groups = {"integration"})
  public void testRequestAcknowledgeCancel() throws Exception {

    Principal submitter = Mockito.mock(Principal.class);

    Contract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);

    BookingService bookingService = newBookingService();

    BookingResult res0 = bookingService.handle(submitter, request);

    Principal carrier = Mockito.mock(Principal.class);

    Contract acknowledge =
        TestSupport.getJsonResource("acknowledge.json", BookingConfirmContract.class);
    acknowledge.setBookingId(res0.getBooking().getBookingId());

    BookingResult res1 = bookingService.handle(carrier, acknowledge);

    verifyAcknowleged(bookingService, request, acknowledge, res1);

    Contract cancel = TestSupport.getJsonResource("cancel.json", BookingConfirmContract.class);
    cancel.setBookingId(res0.getBooking().getBookingId());

    BookingResult res2 = bookingService.handle(submitter, cancel);

    verifyCancelled(bookingService, request, cancel, res2);
  }

  private void verifyCancelled(
      BookingService bookingService, Contract request, Contract cancel, BookingResult res)
      throws Exception {

    Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);

    BookingDao bookingDao = bookingService.getBookingDao();
    Optional<Booking> ob = bookingDao.findOne(res.getBooking().getBookingId());

    Assert.assertNotNull(ob);
    Assert.assertTrue(ob.isPresent());

    Booking booking = ob.get();
    Assert.assertNotNull(booking.getBookingId());
    Assert.assertNotNull(booking.getBookerId());
    Assert.assertEquals(booking.getBookerId(), request.getBookerId());
    Assert.assertNotNull(booking.getCarrierId());
    Assert.assertEquals(booking.getCarrierId(), request.getCarrierId());
    Assert.assertNotNull(booking.getState());
    Assert.assertEquals(booking.getState(), BookingState.CANCEL);

    BookingDetailDao bookingDetailDao = bookingService.getBookingDetailDao();
    List<BookingDetail> details = bookingDetailDao.findByBookingId(ob.get().getBookingId());

    Assert.assertNotNull(details);
    Assert.assertTrue(details.size() == 3);

    int last = details.size() - 1;
    BookingDetail detail = details.get(last);
    Assert.assertNotNull(detail.getBookingId());
    Assert.assertEquals(detail.getBookingId(), booking.getBookingId());
    Assert.assertEquals(detail.getPayload(), cancel);
  }
}

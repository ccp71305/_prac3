package com.inttra.mercury.booking.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.util.CollectionSupport;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.mock;

public class BookingDetailDaoTest extends AbstractIntegrationTest {

    private BookingDetail newBookingDetail(String bookingId, String inttraReferenceNumber, BookingState state, Contract contract, Date expiresOn) {

        BookingDetail detail = new BookingDetail(bookingId, inttraReferenceNumber, contract, expiresOn);
        detail.setChannel(Channel.WEB);
        detail.setState(state);
        OffsetDateTime now = OffsetDateTime.now();
        Audit a = new Audit();
        a.setCreatedById("1234");
        a.setCreatedBy("stooge@test.com");
        a.setCreatedDateUtc(now);
        detail.setAudit(a);

        return detail;

    }

    @Test(groups = {"integration"})
    public void testFindByBookingId() throws Exception {

        BookingDetailDao bookingDetailDao = getInstance(BookingDetailDao.class);

        String inttraReference = TestSupport.genRandomString("INTTRARef_");
        String bookingId = TestSupport.genRandomString("BOOKING_");
        String carrierScac = TestSupport.genRandomString("SCAC_");

        OffsetDateTime now = OffsetDateTime.now();

        BookingRequestContract requestContract = new BookingRequestContract();
        requestContract.setInttraReference(inttraReference);
        requestContract.setBookingState(BookingState.REQUEST);

        BookingDetail detail0 = newBookingDetail(bookingId, inttraReference, BookingState.REQUEST, requestContract,
                Date.from(now.plusDays(400).toInstant()));
        detail0.setCarrierScac(carrierScac);
        bookingDetailDao.save(detail0);

        List<BookingDetail> bds0 = bookingDetailDao.findByInttraReferenceNumber(inttraReference);

        Assert.assertNotNull(bds0);
        Assert.assertEquals(bds0.size(), 1);
        Assert.assertEquals(bds0.get(0), detail0);

        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setInttraReference(inttraReference);
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);
        BookingDetail detail1 = newBookingDetail(bookingId, inttraReference, BookingState.CONFIRM, confirmPendingMessage, detail0.getExpiresOn());
        detail1.setCarrierScac(carrierScac);
        bookingDetailDao.save(detail1);
        List<BookingDetail> bds1 = bookingDetailDao.findByInttraReferenceNumber(inttraReference);
        Assert.assertEquals(bds1.size(), 2);
        Assert.assertEquals(bds1.get(0), detail0);
        Assert.assertEquals(bds1.get(1), detail1);
    }

    private List<BookingDetail> genRequestConfirm(String bookingId, String inttraReferenceNumber, String bookerId,
                                                  String shipmentId, String carrierId, String carrierReferenceNumber,
                                                  String carrierScac) throws Exception {

        OffsetDateTime now = OffsetDateTime.now();

        BookingRequestContract requestContract = new BookingRequestContract();
        requestContract.setShipmentId(shipmentId);
        requestContract.setInttraReference(inttraReferenceNumber);
        requestContract.setBookingState(BookingState.REQUEST);
        requestContract.getParties().add(TransactionParty.builder().partyINTTRACompanyId(carrierId).partyRole(String.valueOf(PartyRole.Carrier)).build());
        requestContract.getParties().add(TransactionParty.builder().partyINTTRACompanyId(carrierId).partyRole(String.valueOf(PartyRole.Booker)).build());


        BookingDetail detail0 = newBookingDetail(bookingId, inttraReferenceNumber, BookingState.REQUEST, requestContract,
                Date.from(now.plusDays(400).toInstant()));
        detail0.setCarrierId(carrierId);
        detail0.setBookerId(bookerId);
        detail0.setShipmentId(shipmentId);
        detail0.setCarrierScac(carrierScac);

        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();

        confirmPendingMessage.setInttraReference(inttraReferenceNumber);
        confirmPendingMessage.setBookingState(BookingState.CONFIRM);
        confirmPendingMessage.setCarrierReferenceNumber(carrierReferenceNumber);


        Thread.sleep(10);

        BookingDetail detail1 = newBookingDetail(bookingId, inttraReferenceNumber, BookingState.CONFIRM,
                confirmPendingMessage, Date.from(now.plusDays(400).toInstant()));
        detail1.setCarrierId(carrierId);
        detail1.setCarrierReferenceNumber(carrierReferenceNumber);
        detail1.setCarrierScac(carrierScac);

        return CollectionSupport.list(detail0, detail1);

    }

    @Test(groups = {"integration"})
    public void testFindByCarrierIdAndCarrierReferenceNumber() throws Exception {

        BookingDetailDao bookingDetailDao = getInstance(BookingDetailDao.class);

        String bookingId = TestSupport.genRandomString("BOOKING_");

        String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");

        String bookerId = TestSupport.genRandomString("SHIPPER_");

        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");

        String carrierScac = TestSupport.genRandomString("SCAC_");

        List<BookingDetail> details = genRequestConfirm(bookingId, inttraReferenceNumber, bookerId,
                shipmentId, carrierId, carrierReferenceNumber, carrierScac);
        details.forEach(detail -> bookingDetailDao.save(detail));

        List<BookingDetail> found = bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);

        Assert.assertNotNull(found);
        Assert.assertEquals(found.size(), 2);
        Assert.assertEquals(found.get(0), details.get(0));
        Assert.assertEquals(found.get(1), details.get(1));
    }

    @Test(groups = {"integration"})
    public void testFindByCarrierIdAndCarrierReferenceNumberMultiple() throws Exception {

        BookingDetailDao bookingDetailDao = getInstance(BookingDetailDao.class);

        String bookerId = TestSupport.genRandomString("SHIPPER_");

        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");

        String carrierScac = TestSupport.genRandomString("SCAC_");

        Set<String> bookingIds = CollectionSupport.set(TestSupport.genRandomString("BOOKING_"),
                TestSupport.genRandomString("BOOKING_"), TestSupport.genRandomString("BOOKING_"));

        List<BookingDetail> all = new ArrayList<>();
        for (String bookingId : bookingIds) {
            String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");
            List<BookingDetail> details = genRequestConfirm(bookingId, inttraReferenceNumber, bookerId, shipmentId, carrierId, carrierReferenceNumber, carrierScac);
            details.forEach(detail -> bookingDetailDao.save(detail));
            all.addAll(details);
        }

        List<BookingDetail> found = bookingDetailDao.findByCarrierIdAndCarrierReferenceNumber(carrierId, carrierReferenceNumber);

        Assert.assertNotNull(found);
        Assert.assertEquals(found.size(), all.size());
        Assert.assertTrue(found.containsAll(all));

    }

    @Test(groups = {"integration"})
    public void testFindByBookerIdAndShipmentId() throws Exception {

        BookingDetailDao bookingDetailDao = getInstance(BookingDetailDao.class);

        String bookingId = TestSupport.genRandomString("BOOKING_");

        String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");

        String bookerId = TestSupport.genRandomString("SHIPPER_");

        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");

        String carrierScac = TestSupport.genRandomString("SCAC_");

        List<BookingDetail> details = genRequestConfirm(bookingId, inttraReferenceNumber, bookerId, shipmentId, carrierId, carrierReferenceNumber, carrierScac);
        details.forEach(detail -> bookingDetailDao.save(detail));

        List<BookingDetail> found = bookingDetailDao.findBySubmitterIdAndShipmentId(bookerId, shipmentId);

        Assert.assertNotNull(found);
        Assert.assertEquals(found.size(), 2);
        Assert.assertEquals(found.get(0), details.get(0));
        Assert.assertEquals(found.get(1), details.get(1));
    }

    @Test(groups = {"integration"})
    public void testFindByBookerIdAndShipmentIdMultiple() throws Exception {

        BookingDetailDao bookingDetailDao = getInstance(BookingDetailDao.class);

        String bookerId = TestSupport.genRandomString("SHIPPER_");

        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");

        String carrierScac = TestSupport.genRandomString("SCAC_");

        Set<String> bookingIds = CollectionSupport.set(TestSupport.genRandomString("BOOKING_"), TestSupport.genRandomString("BOOKING_"), TestSupport.genRandomString("BOOKING_"));

        List<BookingDetail> all = new ArrayList<BookingDetail>();
        for (String bookingId : bookingIds) {
            String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");
            List<BookingDetail> details = genRequestConfirm(bookingId, inttraReferenceNumber, bookerId, shipmentId, carrierId, carrierReferenceNumber, carrierScac);
            details.forEach(detail -> bookingDetailDao.save(detail));
            all.addAll(details);
        }
        List<BookingDetail> found = bookingDetailDao.findBySubmitterIdAndShipmentId(bookerId, shipmentId);
        Assert.assertNotNull(found);
        Assert.assertEquals(found.size(), all.size());
        Assert.assertTrue(found.containsAll(all));

    }

    @Test(groups = {"integration"})
    public void testFindByBookingIds() throws Exception {

        BookingDetailDao bookingDetailDao = getInstance(BookingDetailDao.class);

        String bookerId = TestSupport.genRandomString("SHIPPER_");

        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");

        String carrierScac = TestSupport.genRandomString("SCAC_");

        Set<String> bookingIds = CollectionSupport.set(TestSupport.genRandomString("BOOKING_"), TestSupport.genRandomString("BOOKING_"), TestSupport.genRandomString("BOOKING_"));

        List<BookingDetail> all = new ArrayList<>();
        for (String bookingId : bookingIds) {
            String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");
            List<BookingDetail> details = genRequestConfirm(bookingId, inttraReferenceNumber, bookerId, shipmentId, carrierId, carrierReferenceNumber, carrierScac);
            details.forEach(detail -> bookingDetailDao.save(detail));
            all.addAll(details);
        }

        List<BookingDetail> found = bookingDetailDao.findByBookingIds(bookingIds);

        Assert.assertNotNull(found);
        Assert.assertEquals(found.size(), all.size());
        Assert.assertTrue(found.containsAll(all));

    }

    @Test(groups = {"integration"})
    public void testFindByCarrierScacAndCarrierReferenceNumber() throws Exception {

        BookingDetailDao bookingDetailDao = getInstance(BookingDetailDao.class);

        String bookerId = TestSupport.genRandomString("SHIPPER_");

        String shipmentId = TestSupport.genRandomString("SCAC_");

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");

        String carrierScac = TestSupport.genRandomString("SCAC_");

        Set<String> bookingIds = CollectionSupport.set(TestSupport.genRandomString("BOOKING_"), TestSupport.genRandomString("BOOKING_"), TestSupport.genRandomString("BOOKING_"));

        List<BookingDetail> all = new ArrayList<>();
        for (String bookingId : bookingIds) {
            String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");
            List<BookingDetail> details = genRequestConfirm(bookingId, inttraReferenceNumber, bookerId, shipmentId, carrierId, carrierReferenceNumber, carrierScac);
            details.forEach(detail -> bookingDetailDao.save(detail));
            all.addAll(details);
        }

        List<BookingDetail> found = bookingDetailDao.findByCarrierScacAndCarrierReferenceNumber(carrierScac, carrierReferenceNumber);

        Assert.assertNotNull(found);
        Assert.assertEquals(found.size(), all.size());
        Assert.assertTrue(found.containsAll(all));

    }

    @Test
    public void shouldNotTrimOneVersion() {
        BookingDetailDao bookingDetailDao = new BookingDetailDao(mock(DynamoDBMapper.class), mock(DynamoDBMapperConfig.class));
        List<BookingDetail> bookingDetails = new ArrayList<>();
        BookingDetail bookingDetail = new BookingDetail();
        bookingDetail.setState(BookingState.REQUEST);
        bookingDetail.setSequenceNumber("m_1571198797978_REQUEST");
        bookingDetails.add(bookingDetail);

        List<BookingDetail> trimmedBookingDetails = bookingDetailDao.trimBookingVersionsList(bookingDetails);

        Assert.assertEquals(trimmedBookingDetails.size(), 1);
    }

    @Test
    public void shouldTrimConfirms() {
        BookingDetailDao bookingDetailDao = new BookingDetailDao(mock(DynamoDBMapper.class), mock(DynamoDBMapperConfig.class));
        List<BookingDetail> bookingDetails = new ArrayList<>();
        BookingDetail bookingDetail;
        for (int index = 0; index < 15; index++) {
            bookingDetail = new BookingDetail();
            bookingDetail.setState(BookingState.CONFIRM);
            bookingDetail.setSequenceNumber("m_" + index + "_CONFIRM");
            bookingDetails.add(bookingDetail);
        }

        List<BookingDetail> bookingDetails2 = bookingDetailDao.trimBookingVersionsList(bookingDetails);

        Assert.assertEquals(bookingDetails2.size(), 10);
    }

    @Test
    public void shouldTrimConfirmsMutlipleStates() {
        BookingDetailDao bookingDetailDao = new BookingDetailDao(mock(DynamoDBMapper.class), mock(DynamoDBMapperConfig.class));
        List<BookingDetail> bookingDetails = new ArrayList<>();
        BookingDetail bookingDetail = new BookingDetail();
        bookingDetail.setState(BookingState.REQUEST);
        bookingDetail.setSequenceNumber("m_1571198797978_REQUEST");
        bookingDetails.add(bookingDetail);
        for (int index = 0; index < 10; index++) {
            bookingDetail = new BookingDetail();
            bookingDetail.setState(BookingState.CONFIRM);
            bookingDetail.setSequenceNumber("m_" + index + "_CONFIRM");
            bookingDetails.add(bookingDetail);
        }
        bookingDetail = new BookingDetail();
        bookingDetail.setState(BookingState.AMEND);
        bookingDetail.setSequenceNumber("m_1571198797978_AMEND");
        bookingDetails.add(bookingDetail);
        for (int index = 0; index < 25; index++) {
            bookingDetail = new BookingDetail();
            bookingDetail.setState(BookingState.CONFIRM);
            bookingDetail.setSequenceNumber("m_" + index + "_CONFIRM");
            bookingDetails.add(bookingDetail);
        }

        List<BookingDetail> bookingDetails2 = bookingDetailDao.trimBookingVersionsList(bookingDetails);

        Assert.assertEquals(bookingDetails2.size(), 22);
    }
}

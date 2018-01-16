package com.inttra.mercury.booking.dao;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.BookingConfirmContract;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts.BCProperties;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRProperties;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransaction;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransactionParty;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionPartyRole;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingConfirmationStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.util.CollectionSupport;

public class BookingDetailDaoTest extends AbstractIntegrationTest {

	private BookingDetail newBookingDetail(String bookingId, Contract contract, Date expiresOn) {
		
		BookingDetail detail = new BookingDetail(bookingId, contract, expiresOn);
		
		OffsetDateTime now = OffsetDateTime.now();
		
        Audit a = new Audit();
        a.setCreatedBy("stooge@test.com");
        a.setLastModifiedBy(a.getCreatedBy());
        a.setCreatedDateUtc(now.toLocalDate());
        a.setLastModifiedDateUtc(now.toLocalDate());
        detail.setAudit(a);
        
        return detail;

	}
	
    @Test(groups = {"integration"})
    public void testFindByBookingId() throws Exception {

        BookingDetailDao bookingDetailDao = getInstance(BookingDetailDao.class);

        String bookingId = TestSupport.genRandomString("BOOKING_");

        OffsetDateTime now = OffsetDateTime.now();

        BookingRequestContract requestContract = new BookingRequestContract();
        requestContract.setBookingId(bookingId);
        requestContract.setBookingState(BookingRequestStateType.BookingRequest);

        BookingDetail detail0 = newBookingDetail(bookingId, requestContract, BookingService.calcExpiresOn(now));
        bookingDetailDao.save(detail0);

        List<BookingDetail> bds0 = bookingDetailDao.findByBookingId(bookingId);

        Assert.assertNotNull(bds0);
        Assert.assertEquals(bds0.size(), 1);
        Assert.assertEquals(bds0.get(0), detail0);
        
        BookingConfirmContract confirmContract = new BookingConfirmContract();
        confirmContract.setBookingId(bookingId);
        confirmContract.setBookingState(BookingConfirmationStateType.BookingConfirmation);
        
        BookingDetail detail1 = newBookingDetail(bookingId, confirmContract, detail0.getExpiresOn());
        
        bookingDetailDao.save(detail1);
        
        List<BookingDetail> bds1 = bookingDetailDao.findByBookingId(bookingId);
        Assert.assertEquals(bds1.size(), 2);
        Assert.assertEquals(bds1.get(0), detail0);
        Assert.assertEquals(bds1.get(1), detail1);
        
    }
    
    private List<BookingDetail> genRequestConfirm(String bookingId, String bookerId, String shipmentId, String carrierId, String carrierReferenceNumber) throws Exception {

        OffsetDateTime now = OffsetDateTime.now();

        BRProperties requestProperties = new BRProperties();
        requestProperties.setShipmentId(shipmentId);
        
        BRTransaction requestTransaction = new BRTransaction();
        requestTransaction.getParties().add(new BRTransactionParty(carrierId, BRTransactionPartyRole.Carrier));
        requestTransaction.getParties().add(new BRTransactionParty(bookerId, BRTransactionPartyRole.Booker));
        
        BookingRequestContract requestContract = new BookingRequestContract();
        requestContract.setBookingId(bookingId);
        requestContract.setBookingState(BookingRequestStateType.BookingRequest);
        requestContract.setProperties(requestProperties);
        requestContract.setTransaction(requestTransaction);

        BookingDetail detail0 = newBookingDetail(bookingId, requestContract, BookingService.calcExpiresOn(now));
        detail0.setCarrierId(carrierId);
        detail0.setBookerId(bookerId);
        detail0.setShipmentId(shipmentId);

        BCProperties confirmProperties = new BCProperties();
        confirmProperties.setCarrierReferenceNumber(carrierReferenceNumber);
        
        BookingConfirmContract confirmContract = new BookingConfirmContract();
        confirmContract.setBookingId(bookingId);
        confirmContract.setBookingState(BookingConfirmationStateType.BookingConfirmation);
        confirmContract.setProperties(confirmProperties);
        
        Thread.sleep(10);

        BookingDetail detail1 = newBookingDetail(bookingId, confirmContract, BookingService.calcExpiresOn(now));
        detail1.setCarrierId(carrierId);
        detail1.setCarrierReferenceNumber(carrierReferenceNumber);
    	
        return CollectionSupport.list(detail0, detail1);
        
    }
    
    @Test(groups = {"integration"})
    public void testFindByCarrierIdAndCarrierReferenceNumber() throws Exception {

        BookingDetailDao bookingDetailDao = getInstance(BookingDetailDao.class);

        String bookingId = TestSupport.genRandomString("BOOKING_");
        
        String bookerId = TestSupport.genRandomString("SHIPPER_");
        
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");
        
        List<BookingDetail> details = genRequestConfirm(bookingId, bookerId, shipmentId, carrierId, carrierReferenceNumber);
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

        Set<String> bookingIds = CollectionSupport.set(TestSupport.genRandomString("BOOKING_"), TestSupport.genRandomString("BOOKING_"), TestSupport.genRandomString("BOOKING_")); 

        List<BookingDetail> all = new ArrayList<BookingDetail>();
        for (String bookingId : bookingIds) {
            List<BookingDetail> details = genRequestConfirm(bookingId, bookerId, shipmentId, carrierId, carrierReferenceNumber);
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
        
        String bookerId = TestSupport.genRandomString("SHIPPER_");
        
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");
        
        List<BookingDetail> details = genRequestConfirm(bookingId, bookerId, shipmentId, carrierId, carrierReferenceNumber);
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

        Set<String> bookingIds = CollectionSupport.set(TestSupport.genRandomString("BOOKING_"), TestSupport.genRandomString("BOOKING_"), TestSupport.genRandomString("BOOKING_")); 

        List<BookingDetail> all = new ArrayList<BookingDetail>();
        for (String bookingId : bookingIds) {
            List<BookingDetail> details = genRequestConfirm(bookingId, bookerId, shipmentId, carrierId, carrierReferenceNumber);
            details.forEach(detail -> bookingDetailDao.save(detail));
            all.addAll(details);
        }
        
        List<BookingDetail> found = bookingDetailDao.findBySubmitterIdAndShipmentId(bookerId, shipmentId);

        Assert.assertNotNull(found);
        Assert.assertEquals(found.size(), all.size());
        Assert.assertTrue(found.containsAll(all));
    	
    }
    
    @Test(groups = { "integration" })
    public void testFindByBookingIds() throws Exception {
    	
        BookingDetailDao bookingDetailDao = getInstance(BookingDetailDao.class);

        String bookerId = TestSupport.genRandomString("SHIPPER_");
        
        String shipmentId = TestSupport.genRandomString("SHIPMENT_");

        String carrierId = TestSupport.genRandomString("CARRIER_");

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");

        Set<String> bookingIds = CollectionSupport.set(TestSupport.genRandomString("BOOKING_"), TestSupport.genRandomString("BOOKING_"), TestSupport.genRandomString("BOOKING_")); 

        List<BookingDetail> all = new ArrayList<BookingDetail>();
        for (String bookingId : bookingIds) {
            List<BookingDetail> details = genRequestConfirm(bookingId, bookerId, shipmentId, carrierId, carrierReferenceNumber);
            details.forEach(detail -> bookingDetailDao.save(detail));
            all.addAll(details);
        }
        
        List<BookingDetail> found = bookingDetailDao.findByBookingIds(bookingIds);

        Assert.assertNotNull(found);
        Assert.assertEquals(found.size(), all.size());
        Assert.assertTrue(found.containsAll(all));

    }

}

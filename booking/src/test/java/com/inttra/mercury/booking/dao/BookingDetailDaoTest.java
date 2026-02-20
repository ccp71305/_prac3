package com.inttra.mercury.booking.dao;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.EnumMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.util.CollectionSupport;

import static com.inttra.mercury.booking.dao.BookingDetailDaoTest.BookingAttribute.BOOKING_ID;
import static com.inttra.mercury.booking.dao.BookingDetailDaoTest.BookingAttribute.CARRIER_ID;
import static com.inttra.mercury.booking.dao.BookingDetailDaoTest.BookingAttribute.CARRIER_REFERENCE_NUMBER;
import static com.inttra.mercury.booking.dao.BookingDetailDaoTest.BookingAttribute.CARRIER_SCAC;
import static com.inttra.mercury.booking.dao.BookingDetailDaoTest.BookingAttribute.INTTRA_REFERENCE;
import static org.assertj.core.api.Assertions.assertThat;

public class BookingDetailDaoTest extends AbstractIntegrationTest {
    
    private static EnumMap<BookingAttribute, String> map = new EnumMap<>(BookingAttribute.class);
    
    @AfterEach
    public void cleanup(){
        map.clear();
    }

    /**
     * After DynamoDB enhanced client save, version is auto-set to 1 but the local object is not mutated.
     * Call this on the local object after save to align it with what DynamoDB returns.
     */
    private void normalizeAfterSave(BookingDetail detail) {
        if (detail.getVersion() == null) {
            detail.setVersion(1);
        }
    }

    private BookingDetail newBookingDetail(String bookingId, String inttraReferenceNumber, BookingState state, Contract contract, Date expiresOn) {

        BookingDetail detail = new BookingDetail(bookingId, inttraReferenceNumber, contract, expiresOn);
        detail.setChannel(Channel.WEB);
        detail.setState(state);
        // Use UTC with millisecond precision to survive Jackson round-trip through DynamoDB
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.MILLIS);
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
        normalizeAfterSave(detail0);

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
        normalizeAfterSave(detail1);
        List<BookingDetail> bds1 = bookingDetailDao.findByInttraReferenceNumber(inttraReference);
        Assert.assertEquals(bds1.size(), 2);
        Assert.assertEquals(bds1.get(0), detail0);
        Assert.assertEquals(bds1.get(1), detail1);
    }

    private List<BookingDetail> genRequestConfirm( String bookingId, String inttraReferenceNumber, String bookerId,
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
                confirmPendingMessage,  Date.from(now.plusDays(400).toInstant()));
        detail1.setCarrierId(carrierId);
        detail1.setCarrierReferenceNumber(carrierReferenceNumber);
        detail1.setCarrierScac(carrierScac);

        return CollectionSupport.list(detail0, detail1);

    }

    private void saveAndNormalize(BookingDetailDao dao, List<BookingDetail> details) {
        details.forEach(detail -> {
            dao.save(detail);
            normalizeAfterSave(detail);
        });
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
        saveAndNormalize(bookingDetailDao, details);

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
            saveAndNormalize(bookingDetailDao, details);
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
        saveAndNormalize(bookingDetailDao, details);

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
            saveAndNormalize(bookingDetailDao, details);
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
            saveAndNormalize(bookingDetailDao, details);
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
            saveAndNormalize(bookingDetailDao, details);
            all.addAll(details);
        }

        List<BookingDetail> found = bookingDetailDao.findByCarrierScacAndCarrierReferenceNumber(carrierScac, carrierReferenceNumber);

        Assert.assertNotNull(found);
        Assert.assertEquals(found.size(), all.size());
        Assert.assertTrue(found.containsAll(all));

    }

    @Test(groups = {"integration"})
    public void testFindByBookingIdAndSequenceNumber() {
        BookingDetailDao dao = getInstance(BookingDetailDao.class);
        
        BookingDetail request = getBookingDetail(
            getValue(() -> TestSupport.genRandomString(BOOKING_ID.toString()), false, BOOKING_ID),
            getValue(() -> TestSupport.genRandomString(INTTRA_REFERENCE.toString()), false, INTTRA_REFERENCE),
            getValue(() -> TestSupport.genRandomString(CARRIER_SCAC.toString()), false, CARRIER_SCAC),
            null,
            null,
            BookingState.REQUEST,
            Optional.of(() -> new BookingRequestContract()),
            Optional.empty()
            );
        
        String bookingId = request.getBookingId();
        String seqNoRequest = request.getSequenceNumber();

        dao.save(request);
        normalizeAfterSave(request);
        
        BookingDetail confirm = getBookingDetail(
            getValue(() -> TestSupport.genRandomString(BOOKING_ID.toString()), true, BOOKING_ID), // use same booking id 
            getValue(() -> TestSupport.genRandomString(INTTRA_REFERENCE.toString()), true, INTTRA_REFERENCE), // use same IR #
            getValue(() -> TestSupport.genRandomString(CARRIER_SCAC.toString()), true, CARRIER_SCAC), // use same carrier 
            getValue(() -> TestSupport.genRandomString(CARRIER_REFERENCE_NUMBER.toString()), false, CARRIER_REFERENCE_NUMBER),
            getValue(() -> TestSupport.genRandomString(CARRIER_ID.toString()), false, CARRIER_ID),
            BookingState.CONFIRM,
            Optional.empty(),
            Optional.of(() -> new ConfirmPendingMessage())
        );
        
        String seqNoConfirm = confirm.getSequenceNumber();
        dao.save(confirm);
        normalizeAfterSave(confirm);
        
        BookingDetail reqSearch = dao.findByBookingIdSequenceNumber(bookingId, seqNoRequest);
        assertThat(reqSearch).isNotNull();
        assertThat(reqSearch).isEqualTo(request);
    
        // check for the confirm, same booking id but different sequence number
        BookingDetail confSearch = dao.findByBookingIdSequenceNumber(bookingId, seqNoConfirm);
        assertThat(confSearch).isNotNull();
        assertThat(confSearch).isEqualTo(confirm);
        assertThat(reqSearch).isNotEqualTo(confSearch);
    }
    
    private static String getValue(Supplier<String> supplier, boolean cached, BookingAttribute attribute){        
        String value;
        Function<String, IllegalArgumentException> function = IllegalArgumentException::new;
        if(cached){                       
            return Optional.ofNullable(map.get(attribute)).orElseThrow(
                () -> function.apply("Attribute " + attribute +", not found or is not cached"));
        }else{
            value = supplier.get();
            map.put(attribute, value);
            return Optional.ofNullable(map.get(attribute)).orElseThrow(
                () -> function.apply("Could not generate value for attribute" + attribute));
        }
    }
    
    enum BookingAttribute{
        BOOKING_ID, 
        INTTRA_REFERENCE, 
        CARRIER_SCAC,
        CARRIER_REFERENCE_NUMBER,
        CARRIER_ID
    }
    
    private BookingDetail getBookingDetail(String bookingId,
                                           String inttraRef,
                                           String carrierScac,
                                           String carrierRef,
                                           String carrierId,
                                           BookingState state, 
                                           Optional<Supplier<BookingRequestContract>> reqAmend,
                                           Optional<Supplier<ConfirmPendingMessage>> confPending ) {
        
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.MILLIS);
        BookingRequestContract requestContract = null;
        ConfirmPendingMessage confirmContract = null;
        BookingDetail detail0 = null;
        
        
        if(state == BookingState.REQUEST){
            if(reqAmend.isPresent()) requestContract = reqAmend.get().get();
            
            requestContract.setInttraReference(inttraRef);
            requestContract.setBookingState(state);
            
            detail0 = newBookingDetail(bookingId, inttraRef, state, requestContract,
                Date.from(now.plusDays(400).toInstant()));
            detail0.setCarrierScac(carrierScac);
        }
    
        if(state == BookingState.CONFIRM){
            if(confPending.isPresent()) confirmContract = confPending.get().get();
            confirmContract.setInttraReference(inttraRef);
            confirmContract.setBookingState(state);
            confirmContract.setCarrierReferenceNumber(carrierRef);
            
            detail0 = newBookingDetail(bookingId, inttraRef, state, confirmContract,
                Date.from(now.plusDays(400).toInstant()));
            detail0.setCarrierId(carrierId);
            detail0.setCarrierScac(carrierScac);
            detail0.setCarrierReferenceNumber(carrierRef);
        }
        return detail0;
    }

    @Test(groups = {"integration"})
    public void testFindByCarrierIdAndCBNCoreBookingTrue() {
        BookingDetailDao dao = getInstance(BookingDetailDao.class);

        BookingDetail confirm = getBookingDetail(
                getValue(() -> TestSupport.genRandomString(BOOKING_ID.toString()), false, BOOKING_ID), 
                null, 
                null,
                getValue(() -> TestSupport.genRandomString(CARRIER_REFERENCE_NUMBER.toString()), false, CARRIER_REFERENCE_NUMBER),
                getValue(() -> TestSupport.genRandomString(CARRIER_ID.toString()), false, CARRIER_ID),
                BookingState.CONFIRM,
                Optional.empty(),
                Optional.of(() -> new ConfirmPendingMessage())
        );
        confirm.setCoreBooking(true);
        confirm.setNonInttraBooking(true);
        
        String carrierId = confirm.getCarrierId();
        String cbn = confirm.getCarrierReferenceNumber();
        
        dao.save(confirm);
        normalizeAfterSave(confirm);
        
        // search for the confirm
        List<BookingDetail> details = dao.findByCarrierIdAndCarrierReferenceNumber(carrierId, cbn);
        assertThat(details).isNotNull();
        assertThat(details.size()).isEqualTo(1);
        assertThat(details.get(0)).isEqualTo(confirm);
    }

    @Test(groups = {"integration"})
    public void testGetBookingDetails4BL() throws Exception {
        BookingDetailDao bookingDetailDao = getInstance(BookingDetailDao.class);

        String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");
        String bookingId = TestSupport.genRandomString("BOOKING_");
        OffsetDateTime now = OffsetDateTime.now();
        BookingRequestContract requestContract = new BookingRequestContract();
        requestContract.setInttraReference(inttraReferenceNumber);
        requestContract.setBookingState(BookingState.REQUEST);
        bookingDetailDao.save(newBookingDetail(bookingId, inttraReferenceNumber, BookingState.REQUEST, requestContract,
                Date.from(now.plusDays(400).toInstant())));

        ConfirmPendingMessage pendingMessage = new ConfirmPendingMessage();
        pendingMessage.setInttraReference(inttraReferenceNumber);
        pendingMessage.setBookingState(BookingState.PENDING);
        bookingDetailDao.save(newBookingDetail(bookingId, inttraReferenceNumber, BookingState.CONFIRM, pendingMessage, Date.from(now.plusDays(400).toInstant())));

        BookingRequestContract amendMessage = new BookingRequestContract();
        amendMessage.setInttraReference(inttraReferenceNumber);
        amendMessage.setBookingState(BookingState.AMEND);
        bookingDetailDao.save(newBookingDetail(bookingId, inttraReferenceNumber, BookingState.AMEND, amendMessage,
                Date.from(now.plusDays(400).toInstant())));

        ConfirmPendingMessage confirmMessage = new ConfirmPendingMessage();
        confirmMessage.setInttraReference(inttraReferenceNumber);
        confirmMessage.setBookingState(BookingState.CONFIRM);
        bookingDetailDao.save(newBookingDetail(bookingId, inttraReferenceNumber, BookingState.CONFIRM, confirmMessage, Date.from(now.plusDays(400).toInstant())));

        List<BookingDetail> details = bookingDetailDao.findLatestCarrierAndCustomerVersions(inttraReferenceNumber);

        Assert.assertNotNull(details);
        Assert.assertEquals(details.size(), 2);
        Assert.assertTrue(details.stream().anyMatch(bookingDetail -> BookingState.AMEND == bookingDetail.getState()));
        Assert.assertTrue(details.stream().anyMatch(bookingDetail -> BookingState.CONFIRM == bookingDetail.getState()));
    }

    @Test(groups = {"integration"})
    public void testGetBookingDetails4BLNoResults() throws Exception {
        BookingDetailDao bookingDetailDao = getInstance(BookingDetailDao.class);
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");
        List<BookingDetail> details = bookingDetailDao.findLatestCarrierAndCustomerVersions(inttraReferenceNumber);
        Assert.assertEquals(0, details.size());
    }
    
    
}

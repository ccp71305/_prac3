package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance;

import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingDetail;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Test class for BookingDetailDao abstract class.
 * Tests the concrete method setInTransitValue and verifies abstract method contracts.
 */
public class BookingDetailDaoTest {

    private BookingDetailDao bookingDetailDao;

    /**
     * Concrete implementation of BookingDetailDao for testing purposes
     */
    private static class TestBookingDetailDao extends BookingDetailDao {
        
        private List<LocationCode> locationCodes;
        private List<String> filteredIdList;
        private List<BookingDetail> bookingDetails;
        private boolean prepAdditionalInfoCalled = false;
        private boolean prepBookingDetailsCalled = false;

        @Override
        public List<LocationCode> getLocationCode(List<String> geographyAreaCodeIdList) {
            return locationCodes;
        }

        @Override
        public List<String> getBookingFilteredIdList(RequestParameters requestParameters, List<LocationCode> locationCodeList) {
            return filteredIdList;
        }

        @Override
        public List<BookingDetail> getBookingDetails(List<String> batchedFilterIdList) {
            return bookingDetails;
        }

        @Override
        protected void prepAdditionalInfo(BookingDetail bookingDetail) {
            prepAdditionalInfoCalled = true;
            setInTransitValue(bookingDetail);
        }

        @Override
        protected void prepBookingDetails(List<BookingDetail> bookingDetailList) {
            prepBookingDetailsCalled = true;
            if (bookingDetailList != null && !bookingDetailList.isEmpty()) {
                for (BookingDetail bookingDetail : bookingDetailList) {
                    prepAdditionalInfo(bookingDetail);
                }
            }
        }

        // Setters for test data
        public void setLocationCodes(List<LocationCode> locationCodes) {
            this.locationCodes = locationCodes;
        }

        public void setFilteredIdList(List<String> filteredIdList) {
            this.filteredIdList = filteredIdList;
        }

        public void setBookingDetails(List<BookingDetail> bookingDetails) {
            this.bookingDetails = bookingDetails;
        }

        public boolean isPrepAdditionalInfoCalled() {
            return prepAdditionalInfoCalled;
        }

        public boolean isPrepBookingDetailsCalled() {
            return prepBookingDetailsCalled;
        }

        public void resetFlags() {
            prepAdditionalInfoCalled = false;
            prepBookingDetailsCalled = false;
        }
    }

    @Before
    public void setUp() {
        bookingDetailDao = new TestBookingDetailDao();
    }

    @Test
    public void testSetInTransitValueWithLastReportedEvent() {
        // Setup
        BookingDetail bookingDetail = BookingDetail.builder()
                .bookingId("BK001")
                .lastReportedEvent("Container Loaded")
                .build();

        // Execute
        bookingDetailDao.setInTransitValue(bookingDetail);

        // Verify
        assertNotNull("InTransit should not be null", bookingDetail.getInTransit());
        assertEquals("InTransit should be YES when lastReportedEvent is not empty", 
                "YES", bookingDetail.getInTransit());
    }

    @Test
    public void testSetInTransitValueWithNullLastReportedEvent() {
        // Setup
        BookingDetail bookingDetail = BookingDetail.builder()
                .bookingId("BK002")
                .lastReportedEvent(null)
                .build();

        // Execute
        bookingDetailDao.setInTransitValue(bookingDetail);

        // Verify
        assertNotNull("InTransit should not be null", bookingDetail.getInTransit());
        assertEquals("InTransit should be NO when lastReportedEvent is null", 
                "NO", bookingDetail.getInTransit());
    }

    @Test
    public void testSetInTransitValueWithEmptyLastReportedEvent() {
        // Setup
        BookingDetail bookingDetail = BookingDetail.builder()
                .bookingId("BK003")
                .lastReportedEvent("")
                .build();

        // Execute
        bookingDetailDao.setInTransitValue(bookingDetail);

        // Verify
        assertNotNull("InTransit should not be null", bookingDetail.getInTransit());
        assertEquals("InTransit should be NO when lastReportedEvent is empty", 
                "NO", bookingDetail.getInTransit());
    }

    @Test
    public void testSetInTransitValueWithWhitespaceLastReportedEvent() {
        // Setup - whitespace is NOT considered null/empty by Strings.isNullOrEmpty()
        BookingDetail bookingDetail = BookingDetail.builder()
                .bookingId("BK004")
                .lastReportedEvent("   ")
                .build();

        // Execute
        bookingDetailDao.setInTransitValue(bookingDetail);

        // Verify
        assertNotNull("InTransit should not be null", bookingDetail.getInTransit());
        assertEquals("InTransit should be YES when lastReportedEvent has whitespace", 
                "YES", bookingDetail.getInTransit());
    }

    @Test
    public void testSetInTransitValueWithVariousEvents() {
        // Test with different event values
        String[] events = {
            "Container Gate Out",
            "Container Loaded",
            "Vessel Departed",
            "Container Discharged",
            "Container Gate In",
            "Delivered"
        };

        for (String event : events) {
            BookingDetail bookingDetail = BookingDetail.builder()
                    .bookingId("BK_" + event)
                    .lastReportedEvent(event)
                    .build();

            bookingDetailDao.setInTransitValue(bookingDetail);

            assertEquals("InTransit should be YES for event: " + event, 
                    "YES", bookingDetail.getInTransit());
        }
    }

    @Test
    public void testGetLocationCode() {
        // Setup
        TestBookingDetailDao testDao = (TestBookingDetailDao) bookingDetailDao;
        List<LocationCode> expectedLocationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("USNYC").build(),
                LocationCode.builder().geographyAreaId(2L).unlocCode("USLAX").build()
        );
        testDao.setLocationCodes(expectedLocationCodes);

        List<String> geographyAreaCodeIdList = Arrays.asList("1", "2");

        // Execute
        List<LocationCode> result = bookingDetailDao.getLocationCode(geographyAreaCodeIdList);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return expected location codes", expectedLocationCodes, result);
        assertEquals("Should return 2 location codes", 2, result.size());
    }

    @Test
    public void testGetLocationCodeWithEmptyList() {
        // Setup
        TestBookingDetailDao testDao = (TestBookingDetailDao) bookingDetailDao;
        testDao.setLocationCodes(new ArrayList<>());

        // Execute
        List<LocationCode> result = bookingDetailDao.getLocationCode(new ArrayList<>());

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return empty list", 0, result.size());
    }

    @Test
    public void testGetBookingFilteredIdList() {
        // Setup
        TestBookingDetailDao testDao = (TestBookingDetailDao) bookingDetailDao;
        List<String> expectedIds = Arrays.asList("BK001", "BK002", "BK003");
        testDao.setFilteredIdList(expectedIds);

        RequestParameters requestParameters = RequestParameters.builder().build();
        List<LocationCode> locationCodeList = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).build()
        );

        // Execute
        List<String> result = bookingDetailDao.getBookingFilteredIdList(requestParameters, locationCodeList);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return expected booking IDs", expectedIds, result);
        assertEquals("Should return 3 booking IDs", 3, result.size());
    }

    @Test
    public void testGetBookingFilteredIdListWithNullParameters() {
        // Setup
        TestBookingDetailDao testDao = (TestBookingDetailDao) bookingDetailDao;
        testDao.setFilteredIdList(new ArrayList<>());

        // Execute
        List<String> result = bookingDetailDao.getBookingFilteredIdList(null, null);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return empty list", 0, result.size());
    }

    @Test
    public void testGetBookingDetails() {
        // Setup
        TestBookingDetailDao testDao = (TestBookingDetailDao) bookingDetailDao;
        List<BookingDetail> expectedDetails = Arrays.asList(
                BookingDetail.builder().bookingId("BK001").build(),
                BookingDetail.builder().bookingId("BK002").build()
        );
        testDao.setBookingDetails(expectedDetails);

        List<String> batchedFilterIdList = Arrays.asList("BK001", "BK002");

        // Execute
        List<BookingDetail> result = bookingDetailDao.getBookingDetails(batchedFilterIdList);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return expected booking details", expectedDetails, result);
        assertEquals("Should return 2 booking details", 2, result.size());
    }

    @Test
    public void testGetBookingDetailsWithEmptyList() {
        // Setup
        TestBookingDetailDao testDao = (TestBookingDetailDao) bookingDetailDao;
        testDao.setBookingDetails(new ArrayList<>());

        // Execute
        List<BookingDetail> result = bookingDetailDao.getBookingDetails(new ArrayList<>());

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return empty list", 0, result.size());
    }

    @Test
    public void testPrepAdditionalInfo() {
        // Setup
        TestBookingDetailDao testDao = (TestBookingDetailDao) bookingDetailDao;
        BookingDetail bookingDetail = BookingDetail.builder()
                .bookingId("BK001")
                .lastReportedEvent("Container Loaded")
                .build();

        // Execute
        testDao.prepAdditionalInfo(bookingDetail);

        // Verify
        Assert.assertTrue("prepAdditionalInfo should be called", testDao.isPrepAdditionalInfoCalled());
        assertEquals("InTransit should be set to YES", "YES", bookingDetail.getInTransit());
    }

    @Test
    public void testPrepBookingDetailsWithValidList() {
        // Setup
        TestBookingDetailDao testDao = (TestBookingDetailDao) bookingDetailDao;
        List<BookingDetail> bookingDetailList = Arrays.asList(
                BookingDetail.builder().bookingId("BK001").lastReportedEvent("Event1").build(),
                BookingDetail.builder().bookingId("BK002").lastReportedEvent(null).build(),
                BookingDetail.builder().bookingId("BK003").lastReportedEvent("Event3").build()
        );

        // Execute
        testDao.prepBookingDetails(bookingDetailList);

        // Verify
        Assert.assertTrue("prepBookingDetails should be called", testDao.isPrepBookingDetailsCalled());
        Assert.assertTrue("prepAdditionalInfo should be called", testDao.isPrepAdditionalInfoCalled());
        
        // Verify each booking detail has inTransit set
        assertEquals("First booking should have inTransit YES", "YES", bookingDetailList.get(0).getInTransit());
        assertEquals("Second booking should have inTransit NO", "NO", bookingDetailList.get(1).getInTransit());
        assertEquals("Third booking should have inTransit YES", "YES", bookingDetailList.get(2).getInTransit());
    }

    @Test
    public void testPrepBookingDetailsWithNullList() {
        // Setup
        TestBookingDetailDao testDao = (TestBookingDetailDao) bookingDetailDao;

        // Execute
        testDao.prepBookingDetails(null);

        // Verify
        Assert.assertTrue("prepBookingDetails should be called", testDao.isPrepBookingDetailsCalled());
        // prepAdditionalInfo should NOT be called for null list
        Assert.assertFalse("prepAdditionalInfo should not be called for null list", 
                testDao.isPrepAdditionalInfoCalled());
    }

    @Test
    public void testPrepBookingDetailsWithEmptyList() {
        // Setup
        TestBookingDetailDao testDao = (TestBookingDetailDao) bookingDetailDao;
        List<BookingDetail> emptyList = new ArrayList<>();

        // Execute
        testDao.prepBookingDetails(emptyList);

        // Verify
        Assert.assertTrue("prepBookingDetails should be called", testDao.isPrepBookingDetailsCalled());
        // prepAdditionalInfo should NOT be called for empty list
        Assert.assertFalse("prepAdditionalInfo should not be called for empty list", 
                testDao.isPrepAdditionalInfoCalled());
    }

    @Test
    public void testPrepBookingDetailsMultipleCalls() {
        // Setup
        TestBookingDetailDao testDao = (TestBookingDetailDao) bookingDetailDao;
        List<BookingDetail> firstBatch = Arrays.asList(
                BookingDetail.builder().bookingId("BK001").lastReportedEvent("Event1").build()
        );
        List<BookingDetail> secondBatch = Arrays.asList(
                BookingDetail.builder().bookingId("BK002").lastReportedEvent("").build()
        );

        // Execute first call
        testDao.prepBookingDetails(firstBatch);
        assertEquals("First booking should have inTransit YES", "YES", firstBatch.get(0).getInTransit());

        // Reset flags
        testDao.resetFlags();

        // Execute second call
        testDao.prepBookingDetails(secondBatch);
        
        // Verify
        Assert.assertTrue("prepBookingDetails should be called on second invocation", 
                testDao.isPrepBookingDetailsCalled());
        assertEquals("Second booking should have inTransit NO", "NO", secondBatch.get(0).getInTransit());
    }

    @Test
    public void testSetInTransitValueDoesNotAffectOtherFields() {
        // Setup
        BookingDetail bookingDetail = BookingDetail.builder()
                .bookingId("BK005")
                .status("Active")
                .carrierName("Test Carrier")
                .lastReportedEvent("Container Loaded")
                .build();

        String originalBookingId = bookingDetail.getBookingId();
        String originalStatus = bookingDetail.getStatus();
        String originalCarrierName = bookingDetail.getCarrierName();

        // Execute
        bookingDetailDao.setInTransitValue(bookingDetail);

        // Verify that other fields remain unchanged
        assertEquals("BookingId should remain unchanged", originalBookingId, bookingDetail.getBookingId());
        assertEquals("Status should remain unchanged", originalStatus, bookingDetail.getStatus());
        assertEquals("CarrierName should remain unchanged", originalCarrierName, bookingDetail.getCarrierName());
        assertEquals("InTransit should be set", "YES", bookingDetail.getInTransit());
    }

    @Test
    public void testSetInTransitValueCanBeCalledMultipleTimes() {
        // Setup
        BookingDetail bookingDetail = BookingDetail.builder()
                .bookingId("BK006")
                .lastReportedEvent("Event1")
                .build();

        // Execute first call
        bookingDetailDao.setInTransitValue(bookingDetail);
        assertEquals("First call should set inTransit to YES", "YES", bookingDetail.getInTransit());

        // Modify lastReportedEvent
        bookingDetail.setLastReportedEvent(null);

        // Execute second call
        bookingDetailDao.setInTransitValue(bookingDetail);
        assertEquals("Second call should update inTransit to NO", "NO", bookingDetail.getInTransit());

        // Modify again
        bookingDetail.setLastReportedEvent("Event2");

        // Execute third call
        bookingDetailDao.setInTransitValue(bookingDetail);
        assertEquals("Third call should update inTransit back to YES", "YES", bookingDetail.getInTransit());
    }
}

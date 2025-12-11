package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance;

import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model.BookingDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle.GeographyMapper;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.redshift.BookingDetailRSMapper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Test class for BookingDetailRSDao.
 * Provides 100% test coverage for all methods including constructor, overridden methods, and protected methods.
 */
@RunWith(MockitoJUnitRunner.class)
public class BookingDetailRSDaoTest {

    @Mock
    private BookingDetailRSMapper bookingDetailRSMapper;

    @Mock
    private GeographyMapper geographyMapper;

    private BookingDetailRSDao bookingDetailRSDao;

    @Before
    public void setUp() {
        bookingDetailRSDao = new BookingDetailRSDao(bookingDetailRSMapper, geographyMapper);
    }

    @Test
    public void testConstructor() {
        // Verify that constructor initializes the DAO correctly
        assertNotNull("BookingDetailRSDao should be instantiated", bookingDetailRSDao);
        
        // Create a new instance to test constructor
        BookingDetailRSDao newDao = new BookingDetailRSDao(bookingDetailRSMapper, geographyMapper);
        assertNotNull("New instance should be created", newDao);
    }

    @Test
    public void testGetLocationCode() {
        // Setup
        List<String> geographyAreaCodeIdList = Arrays.asList("1", "2", "3");
        List<LocationCode> expectedLocationCodes = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("USNYC").countryName("United States").build(),
                LocationCode.builder().geographyAreaId(2L).unlocCode("USLAX").countryName("United States").build(),
                LocationCode.builder().geographyAreaId(3L).unlocCode("USCHI").countryName("United States").build()
        );

        when(geographyMapper.getLocationCodes(geographyAreaCodeIdList)).thenReturn(expectedLocationCodes);

        // Execute
        List<LocationCode> result = bookingDetailRSDao.getLocationCode(geographyAreaCodeIdList);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return 3 location codes", 3, result.size());
        assertSame("Should return the same list from mapper", expectedLocationCodes, result);
        assertEquals("First location code should match", "USNYC", result.get(0).getUnlocCode());
        assertEquals("Second location code should match", "USLAX", result.get(1).getUnlocCode());
        assertEquals("Third location code should match", "USCHI", result.get(2).getUnlocCode());
        
        verify(geographyMapper, times(1)).getLocationCodes(geographyAreaCodeIdList);
        verifyNoMoreInteractions(geographyMapper);
    }

    @Test
    public void testGetLocationCodeWithEmptyList() {
        // Setup
        List<String> emptyList = new ArrayList<>();
        List<LocationCode> emptyLocationCodes = new ArrayList<>();

        when(geographyMapper.getLocationCodes(emptyList)).thenReturn(emptyLocationCodes);

        // Execute
        List<LocationCode> result = bookingDetailRSDao.getLocationCode(emptyList);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return empty list", 0, result.size());
        
        verify(geographyMapper, times(1)).getLocationCodes(emptyList);
    }

    @Test
    public void testGetLocationCodeWithNullList() {
        // Setup
        when(geographyMapper.getLocationCodes(null)).thenReturn(null);

        // Execute
        List<LocationCode> result = bookingDetailRSDao.getLocationCode(null);

        // Verify
        assertNull("Result should be null when mapper returns null", result);
        
        verify(geographyMapper, times(1)).getLocationCodes(null);
    }

    @Test
    public void testGetBookingFilteredIdList() {
        // Setup
        RequestParameters requestParameters = RequestParameters.builder()
                .requestId(123L)
                .build();
        
        List<LocationCode> locationCodeList = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("USNYC").build(),
                LocationCode.builder().geographyAreaId(2L).unlocCode("USLAX").build()
        );

        List<String> expectedBookingIds = Arrays.asList("BK001", "BK002", "BK003", "BK004");

        when(bookingDetailRSMapper.getBookingFilteredIdList(requestParameters, locationCodeList))
                .thenReturn(expectedBookingIds);

        // Execute
        List<String> result = bookingDetailRSDao.getBookingFilteredIdList(requestParameters, locationCodeList);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return 4 booking IDs", 4, result.size());
        assertSame("Should return the same list from mapper", expectedBookingIds, result);
        assertEquals("First booking ID should match", "BK001", result.get(0));
        assertEquals("Last booking ID should match", "BK004", result.get(3));
        
        verify(bookingDetailRSMapper, times(1)).getBookingFilteredIdList(requestParameters, locationCodeList);
        verifyNoMoreInteractions(bookingDetailRSMapper);
    }

    @Test
    public void testGetBookingFilteredIdListWithNullParameters() {
        // Setup
        List<String> emptyList = new ArrayList<>();
        when(bookingDetailRSMapper.getBookingFilteredIdList(null, null)).thenReturn(emptyList);

        // Execute
        List<String> result = bookingDetailRSDao.getBookingFilteredIdList(null, null);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return empty list", 0, result.size());
        
        verify(bookingDetailRSMapper, times(1)).getBookingFilteredIdList(null, null);
    }

    @Test
    public void testGetBookingFilteredIdListWithEmptyLocationCodes() {
        // Setup
        RequestParameters requestParameters = RequestParameters.builder().requestId(456L).build();
        List<LocationCode> emptyLocationCodes = new ArrayList<>();
        List<String> expectedIds = Arrays.asList("BK100");

        when(bookingDetailRSMapper.getBookingFilteredIdList(requestParameters, emptyLocationCodes))
                .thenReturn(expectedIds);

        // Execute
        List<String> result = bookingDetailRSDao.getBookingFilteredIdList(requestParameters, emptyLocationCodes);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return 1 booking ID", 1, result.size());
        
        verify(bookingDetailRSMapper, times(1)).getBookingFilteredIdList(requestParameters, emptyLocationCodes);
    }

    @Test
    public void testGetBookingDetails() {
        // Setup
        List<String> batchedFilterIdList = Arrays.asList("BK001", "BK002", "BK003");
        
        List<BookingDetail> mockBookingDetails = Arrays.asList(
                BookingDetail.builder()
                        .bookingId("BK001")
                        .status("Active")
                        .lastReportedEvent("Container Loaded")
                        .build(),
                BookingDetail.builder()
                        .bookingId("BK002")
                        .status("Completed")
                        .lastReportedEvent(null)
                        .build(),
                BookingDetail.builder()
                        .bookingId("BK003")
                        .status("Active")
                        .lastReportedEvent("Vessel Departed")
                        .build()
        );

        when(bookingDetailRSMapper.getBookingDetails(batchedFilterIdList)).thenReturn(mockBookingDetails);

        // Execute
        List<BookingDetail> result = bookingDetailRSDao.getBookingDetails(batchedFilterIdList);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return 3 booking details", 3, result.size());
        
        // Verify prepBookingDetails was called and inTransit values are set
        assertEquals("First booking should have inTransit YES", "YES", result.get(0).getInTransit());
        assertEquals("Second booking should have inTransit NO", "NO", result.get(1).getInTransit());
        assertEquals("Third booking should have inTransit YES", "YES", result.get(2).getInTransit());
        
        verify(bookingDetailRSMapper, times(1)).getBookingDetails(batchedFilterIdList);
        verifyNoMoreInteractions(bookingDetailRSMapper);
    }

    @Test
    public void testGetBookingDetailsWithEmptyList() {
        // Setup
        List<String> emptyList = new ArrayList<>();
        List<BookingDetail> emptyBookingDetails = new ArrayList<>();

        when(bookingDetailRSMapper.getBookingDetails(emptyList)).thenReturn(emptyBookingDetails);

        // Execute
        List<BookingDetail> result = bookingDetailRSDao.getBookingDetails(emptyList);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return empty list", 0, result.size());
        
        verify(bookingDetailRSMapper, times(1)).getBookingDetails(emptyList);
    }

    @Test
    public void testGetBookingDetailsWithNullList() {
        // Setup
        when(bookingDetailRSMapper.getBookingDetails(null)).thenReturn(null);

        // Execute
        List<BookingDetail> result = bookingDetailRSDao.getBookingDetails(null);

        // Verify - prepBookingDetails handles null gracefully
        assertNull("Result should be null when mapper returns null", result);
        
        verify(bookingDetailRSMapper, times(1)).getBookingDetails(null);
    }

    @Test
    public void testGetBookingDetailsWithSingleBooking() {
        // Setup
        List<String> singleIdList = Arrays.asList("BK999");
        
        List<BookingDetail> singleBookingDetail = Arrays.asList(
                BookingDetail.builder()
                        .bookingId("BK999")
                        .status("Active")
                        .lastReportedEvent("Container Gate Out")
                        .build()
        );

        when(bookingDetailRSMapper.getBookingDetails(singleIdList)).thenReturn(singleBookingDetail);

        // Execute
        List<BookingDetail> result = bookingDetailRSDao.getBookingDetails(singleIdList);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return 1 booking detail", 1, result.size());
        assertEquals("Booking should have inTransit YES", "YES", result.get(0).getInTransit());
        assertEquals("Booking ID should match", "BK999", result.get(0).getBookingId());
        
        verify(bookingDetailRSMapper, times(1)).getBookingDetails(singleIdList);
    }

    @Test
    public void testPrepAdditionalInfo() {
        // Setup
        BookingDetail bookingDetail = BookingDetail.builder()
                .bookingId("BK100")
                .lastReportedEvent("Container Loaded")
                .build();

        // Execute
        bookingDetailRSDao.prepAdditionalInfo(bookingDetail);

        // Verify
        assertEquals("InTransit should be set to YES", "YES", bookingDetail.getInTransit());
    }

    @Test
    public void testPrepAdditionalInfoWithNullEvent() {
        // Setup
        BookingDetail bookingDetail = BookingDetail.builder()
                .bookingId("BK101")
                .lastReportedEvent(null)
                .build();

        // Execute
        bookingDetailRSDao.prepAdditionalInfo(bookingDetail);

        // Verify
        assertEquals("InTransit should be set to NO", "NO", bookingDetail.getInTransit());
    }

    @Test
    public void testPrepAdditionalInfoWithEmptyEvent() {
        // Setup
        BookingDetail bookingDetail = BookingDetail.builder()
                .bookingId("BK102")
                .lastReportedEvent("")
                .build();

        // Execute
        bookingDetailRSDao.prepAdditionalInfo(bookingDetail);

        // Verify
        assertEquals("InTransit should be set to NO", "NO", bookingDetail.getInTransit());
    }

    @Test
    public void testPrepBookingDetailsWithValidList() {
        // Setup
        List<BookingDetail> bookingDetailList = Arrays.asList(
                BookingDetail.builder().bookingId("BK001").lastReportedEvent("Event1").build(),
                BookingDetail.builder().bookingId("BK002").lastReportedEvent(null).build(),
                BookingDetail.builder().bookingId("BK003").lastReportedEvent("").build(),
                BookingDetail.builder().bookingId("BK004").lastReportedEvent("Event4").build()
        );

        // Execute
        bookingDetailRSDao.prepBookingDetails(bookingDetailList);

        // Verify
        assertEquals("First booking should have inTransit YES", "YES", bookingDetailList.get(0).getInTransit());
        assertEquals("Second booking should have inTransit NO", "NO", bookingDetailList.get(1).getInTransit());
        assertEquals("Third booking should have inTransit NO", "NO", bookingDetailList.get(2).getInTransit());
        assertEquals("Fourth booking should have inTransit YES", "YES", bookingDetailList.get(3).getInTransit());
    }

    @Test
    public void testPrepBookingDetailsWithNullList() {
        // Execute - should not throw exception
        bookingDetailRSDao.prepBookingDetails(null);

        // Verify - no exception thrown means test passes
        Assert.assertTrue("prepBookingDetails should handle null list gracefully", true);
    }

    @Test
    public void testPrepBookingDetailsWithEmptyList() {
        // Setup
        List<BookingDetail> emptyList = new ArrayList<>();

        // Execute - should not throw exception
        bookingDetailRSDao.prepBookingDetails(emptyList);

        // Verify - no exception thrown and list remains empty
        assertEquals("List should remain empty", 0, emptyList.size());
    }

    @Test
    public void testPrepBookingDetailsWithSingleItem() {
        // Setup
        List<BookingDetail> singleItemList = Arrays.asList(
                BookingDetail.builder().bookingId("BK_SINGLE").lastReportedEvent("Test Event").build()
        );

        // Execute
        bookingDetailRSDao.prepBookingDetails(singleItemList);

        // Verify
        assertEquals("Single booking should have inTransit YES", "YES", singleItemList.get(0).getInTransit());
    }

    @Test
    public void testPrepBookingDetailsPreservesOtherFields() {
        // Setup
        List<BookingDetail> bookingDetailList = Arrays.asList(
                BookingDetail.builder()
                        .bookingId("BK_PRESERVE")
                        .status("Active")
                        .carrierName("Test Carrier")
                        .carrierId("CARR001")
                        .lastReportedEvent("Container Loaded")
                        .build()
        );

        // Execute
        bookingDetailRSDao.prepBookingDetails(bookingDetailList);

        // Verify that other fields are preserved
        BookingDetail result = bookingDetailList.get(0);
        assertEquals("BookingId should be preserved", "BK_PRESERVE", result.getBookingId());
        assertEquals("Status should be preserved", "Active", result.getStatus());
        assertEquals("CarrierName should be preserved", "Test Carrier", result.getCarrierName());
        assertEquals("CarrierId should be preserved", "CARR001", result.getCarrierId());
        assertEquals("InTransit should be set", "YES", result.getInTransit());
    }

    @Test
    public void testGetBookingDetailsCallsPrepBookingDetails() {
        // Setup
        List<String> batchedFilterIdList = Arrays.asList("BK_TEST1", "BK_TEST2");
        
        List<BookingDetail> mockBookingDetails = Arrays.asList(
                BookingDetail.builder().bookingId("BK_TEST1").lastReportedEvent("Event").build(),
                BookingDetail.builder().bookingId("BK_TEST2").lastReportedEvent(null).build()
        );

        when(bookingDetailRSMapper.getBookingDetails(batchedFilterIdList)).thenReturn(mockBookingDetails);

        // Execute
        List<BookingDetail> result = bookingDetailRSDao.getBookingDetails(batchedFilterIdList);

        // Verify that prepBookingDetails was invoked (by checking inTransit values are set)
        assertNotNull("Result should not be null", result);
        assertNotNull("First booking inTransit should be set", result.get(0).getInTransit());
        assertNotNull("Second booking inTransit should be set", result.get(1).getInTransit());
        assertEquals("First booking inTransit should be YES", "YES", result.get(0).getInTransit());
        assertEquals("Second booking inTransit should be NO", "NO", result.get(1).getInTransit());
        
        verify(bookingDetailRSMapper, times(1)).getBookingDetails(batchedFilterIdList);
    }

    @Test
    public void testMultipleCallsToGetBookingDetails() {
        // Setup - first call
        List<String> firstBatch = Arrays.asList("BK_A1");
        List<BookingDetail> firstResult = Arrays.asList(
                BookingDetail.builder().bookingId("BK_A1").lastReportedEvent("Event1").build()
        );

        // Setup - second call
        List<String> secondBatch = Arrays.asList("BK_B1", "BK_B2");
        List<BookingDetail> secondResult = Arrays.asList(
                BookingDetail.builder().bookingId("BK_B1").lastReportedEvent(null).build(),
                BookingDetail.builder().bookingId("BK_B2").lastReportedEvent("Event2").build()
        );

        when(bookingDetailRSMapper.getBookingDetails(firstBatch)).thenReturn(firstResult);
        when(bookingDetailRSMapper.getBookingDetails(secondBatch)).thenReturn(secondResult);

        // Execute first call
        List<BookingDetail> result1 = bookingDetailRSDao.getBookingDetails(firstBatch);

        // Verify first call
        assertEquals("First call should return 1 booking", 1, result1.size());
        assertEquals("First booking should have inTransit YES", "YES", result1.get(0).getInTransit());

        // Execute second call
        List<BookingDetail> result2 = bookingDetailRSDao.getBookingDetails(secondBatch);

        // Verify second call
        assertEquals("Second call should return 2 bookings", 2, result2.size());
        assertEquals("First booking in second batch should have inTransit NO", "NO", result2.get(0).getInTransit());
        assertEquals("Second booking in second batch should have inTransit YES", "YES", result2.get(1).getInTransit());

        verify(bookingDetailRSMapper, times(1)).getBookingDetails(firstBatch);
        verify(bookingDetailRSMapper, times(1)).getBookingDetails(secondBatch);
    }

    @Test
    public void testGetBookingDetailsWithLargeList() {
        // Setup - large list of booking IDs
        List<String> largeIdList = new ArrayList<>();
        List<BookingDetail> largeBookingList = new ArrayList<>();
        
        for (int i = 0; i < 100; i++) {
            String bookingId = "BK_LARGE_" + i;
            largeIdList.add(bookingId);
            largeBookingList.add(BookingDetail.builder()
                    .bookingId(bookingId)
                    .lastReportedEvent(i % 2 == 0 ? "Event" : null)
                    .build());
        }

        when(bookingDetailRSMapper.getBookingDetails(largeIdList)).thenReturn(largeBookingList);

        // Execute
        List<BookingDetail> result = bookingDetailRSDao.getBookingDetails(largeIdList);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return 100 booking details", 100, result.size());
        
        // Verify that inTransit is set for all bookings
        for (int i = 0; i < result.size(); i++) {
            BookingDetail detail = result.get(i);
            assertNotNull("InTransit should be set for booking " + i, detail.getInTransit());
            String expectedInTransit = (i % 2 == 0) ? "YES" : "NO";
            assertEquals("InTransit should match for booking " + i, expectedInTransit, detail.getInTransit());
        }
        
        verify(bookingDetailRSMapper, times(1)).getBookingDetails(largeIdList);
    }
}

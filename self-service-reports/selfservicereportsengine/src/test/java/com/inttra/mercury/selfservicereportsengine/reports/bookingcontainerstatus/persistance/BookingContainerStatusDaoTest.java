package com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.persistance;

import com.inttra.mercury.selfservicereportsengine.engine.model.AdditionalParameters;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.model.BookingContainerStatusDetail;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.model.BookingContainerStatusSummary;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.persistance.mapper.BookingContainerStatusMapper;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class BookingContainerStatusDaoTest {

    @Mock
    private BookingContainerStatusMapper mapper;

    @Mock
    private RequestParameters requestParameters;

    @Mock
    private AdditionalParameters additionalParameters;

    @Captor
    private ArgumentCaptor<List<String>> idListCaptor;

    @Captor
    private ArgumentCaptor<Long> requestIdCaptor;

    private BookingContainerStatusDao dao;

    private final long requestId = 12345L;
    private final int batchSize = 25;

    @Before
    public void setUp() {
        dao = new BookingContainerStatusDao(mapper);
    }

    @Test
    public void testConstructorWithValidMapper() {
        BookingContainerStatusDao testDao = new BookingContainerStatusDao(mapper);
        assertNotNull("DAO should be created successfully", testDao);
    }

    @Test
    public void testGetFilteredIdListWithValidParameters() {
        // Setup
        List<String> expectedIdList = Arrays.asList("ID1", "ID2", "ID3", "ID4", "ID5");
        when(mapper.getBookingContainerFilteredIdList(requestParameters, additionalParameters, requestId))
                .thenReturn(expectedIdList);

        // Execute
        List<String> result = dao.getFilteredIdList(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return expected ID list", expectedIdList, result);
        assertEquals("Should have 5 IDs", Integer.valueOf(5), Integer.valueOf(result.size()));
        verify(mapper, times(1)).getBookingContainerFilteredIdList(requestParameters, additionalParameters, requestId);
    }

    @Test
    public void testGetFilteredIdListWithEmptyResult() {
        // Setup
        when(mapper.getBookingContainerFilteredIdList(requestParameters, additionalParameters, requestId))
                .thenReturn(Collections.emptyList());

        // Execute
        List<String> result = dao.getFilteredIdList(requestParameters, additionalParameters, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(mapper, times(1)).getBookingContainerFilteredIdList(requestParameters, additionalParameters, requestId);
    }

    @Test
    public void testGetFilteredIdListWithNullParameters() {
        // Setup
        List<String> expectedIdList = Arrays.asList("ID1");
        when(mapper.getBookingContainerFilteredIdList(null, null, requestId))
                .thenReturn(expectedIdList);

        // Execute
        List<String> result = dao.getFilteredIdList(null, null, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should return expected ID list", expectedIdList, result);
        verify(mapper, times(1)).getBookingContainerFilteredIdList(null, null, requestId);
    }

    @Test
    public void testGetBookingContainerStatusDetailsWithSingleBatch() {
        // Setup - ID list smaller than batch size
        List<String> idList = Arrays.asList("ID1", "ID2", "ID3");
        List<BookingContainerStatusDetail> mockDetails = createMockDetails(3);
        
        when(mapper.getBookingContainerStatusDetail(anyList(), eq(requestId)))
                .thenReturn(mockDetails);

        // Execute
        List<BookingContainerStatusDetail> result = dao.getBookingContainerStatusDetails(idList, batchSize, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should have 3 details", Integer.valueOf(3), Integer.valueOf(result.size()));
        verify(mapper, times(1)).getBookingContainerStatusDetail(idListCaptor.capture(), eq(requestId));
        
        List<String> capturedIds = idListCaptor.getValue();
        assertEquals("Should process all IDs in single batch", Integer.valueOf(3), Integer.valueOf(capturedIds.size()));
        assertTrue("Should contain ID1", capturedIds.contains("ID1"));
        assertTrue("Should contain ID2", capturedIds.contains("ID2"));
        assertTrue("Should contain ID3", capturedIds.contains("ID3"));
    }

    @Test
    public void testGetBookingContainerStatusDetailsWithMultipleBatches() {
        // Setup - ID list larger than batch size (30 IDs with batch size 25)
        List<String> idList = new ArrayList<>();
        for (int i = 1; i <= 30; i++) {
            idList.add("ID" + i);
        }

        // First batch returns 25 details, second batch returns 5 details
        List<BookingContainerStatusDetail> firstBatchDetails = createMockDetails(25);
        List<BookingContainerStatusDetail> secondBatchDetails = createMockDetails(5);
        
        when(mapper.getBookingContainerStatusDetail(anyList(), eq(requestId)))
                .thenReturn(firstBatchDetails)
                .thenReturn(secondBatchDetails);

        // Execute
        List<BookingContainerStatusDetail> result = dao.getBookingContainerStatusDetails(idList, batchSize, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should have 30 details (25 + 5)", Integer.valueOf(30), Integer.valueOf(result.size()));
        verify(mapper, times(2)).getBookingContainerStatusDetail(anyList(), eq(requestId));
    }

    @Test
    public void testGetBookingContainerStatusDetailsWithExactBatchSize() {
        // Setup - ID list exactly equal to batch size
        List<String> idList = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            idList.add("ID" + i);
        }

        List<BookingContainerStatusDetail> mockDetails = createMockDetails(25);
        when(mapper.getBookingContainerStatusDetail(anyList(), eq(requestId)))
                .thenReturn(mockDetails);

        // Execute
        List<BookingContainerStatusDetail> result = dao.getBookingContainerStatusDetails(idList, batchSize, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should have 25 details", Integer.valueOf(25), Integer.valueOf(result.size()));
        verify(mapper, times(1)).getBookingContainerStatusDetail(anyList(), eq(requestId));
    }

    @Test
    public void testGetBookingContainerStatusDetailsWithEmptyIdList() {
        // Setup
        List<String> idList = Collections.emptyList();

        // Execute
        List<BookingContainerStatusDetail> result = dao.getBookingContainerStatusDetails(idList, batchSize, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(mapper, never()).getBookingContainerStatusDetail(anyList(), eq(requestId));
    }

    @Test
    public void testGetBookingContainerStatusDetailsWithSmallBatchSize() {
        // Setup - 10 IDs with batch size of 3
        List<String> idList = Arrays.asList("ID1", "ID2", "ID3", "ID4", "ID5", "ID6", "ID7", "ID8", "ID9", "ID10");
        
        // Will be split into 4 batches: [3, 3, 3, 1]
        when(mapper.getBookingContainerStatusDetail(anyList(), eq(requestId)))
                .thenReturn(createMockDetails(3))
                .thenReturn(createMockDetails(3))
                .thenReturn(createMockDetails(3))
                .thenReturn(createMockDetails(1));

        // Execute
        List<BookingContainerStatusDetail> result = dao.getBookingContainerStatusDetails(idList, 3, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should have 10 details (3+3+3+1)", Integer.valueOf(10), Integer.valueOf(result.size()));
        verify(mapper, times(4)).getBookingContainerStatusDetail(anyList(), eq(requestId));
    }

    @Test
    public void testGetBookingContainerStatusDetailsMapperReturnsEmpty() {
        // Setup
        List<String> idList = Arrays.asList("ID1", "ID2");
        when(mapper.getBookingContainerStatusDetail(anyList(), eq(requestId)))
                .thenReturn(Collections.emptyList());

        // Execute
        List<BookingContainerStatusDetail> result = dao.getBookingContainerStatusDetails(idList, batchSize, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty when mapper returns empty", result.isEmpty());
        verify(mapper, times(1)).getBookingContainerStatusDetail(anyList(), eq(requestId));
    }

    @Test
    public void testGetBookingContainerStatusSummariesWithSingleBatch() {
        // Setup - ID list smaller than batch size
        List<String> idList = Arrays.asList("ID1", "ID2", "ID3");
        List<BookingContainerStatusSummary> mockSummaries = createMockSummaries(3);
        
        when(mapper.getBookingContainerStatusSummary(anyList(), eq(requestId)))
                .thenReturn(mockSummaries);

        // Execute
        List<BookingContainerStatusSummary> result = dao.getBookingContainerStatusSummaries(idList, batchSize, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should have 3 summaries", Integer.valueOf(3), Integer.valueOf(result.size()));
        verify(mapper, times(1)).getBookingContainerStatusSummary(idListCaptor.capture(), eq(requestId));
        
        List<String> capturedIds = idListCaptor.getValue();
        assertEquals("Should process all IDs in single batch", Integer.valueOf(3), Integer.valueOf(capturedIds.size()));
        assertTrue("Should contain ID1", capturedIds.contains("ID1"));
        assertTrue("Should contain ID2", capturedIds.contains("ID2"));
        assertTrue("Should contain ID3", capturedIds.contains("ID3"));
    }

    @Test
    public void testGetBookingContainerStatusSummariesWithMultipleBatches() {
        // Setup - ID list larger than batch size (30 IDs with batch size 25)
        List<String> idList = new ArrayList<>();
        for (int i = 1; i <= 30; i++) {
            idList.add("ID" + i);
        }

        // First batch returns 25 summaries, second batch returns 5 summaries
        List<BookingContainerStatusSummary> firstBatchSummaries = createMockSummaries(25);
        List<BookingContainerStatusSummary> secondBatchSummaries = createMockSummaries(5);
        
        when(mapper.getBookingContainerStatusSummary(anyList(), eq(requestId)))
                .thenReturn(firstBatchSummaries)
                .thenReturn(secondBatchSummaries);

        // Execute
        List<BookingContainerStatusSummary> result = dao.getBookingContainerStatusSummaries(idList, batchSize, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should have 30 summaries (25 + 5)", Integer.valueOf(30), Integer.valueOf(result.size()));
        verify(mapper, times(2)).getBookingContainerStatusSummary(anyList(), eq(requestId));
    }

    @Test
    public void testGetBookingContainerStatusSummariesWithExactBatchSize() {
        // Setup - ID list exactly equal to batch size
        List<String> idList = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            idList.add("ID" + i);
        }

        List<BookingContainerStatusSummary> mockSummaries = createMockSummaries(25);
        when(mapper.getBookingContainerStatusSummary(anyList(), eq(requestId)))
                .thenReturn(mockSummaries);

        // Execute
        List<BookingContainerStatusSummary> result = dao.getBookingContainerStatusSummaries(idList, batchSize, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should have 25 summaries", Integer.valueOf(25), Integer.valueOf(result.size()));
        verify(mapper, times(1)).getBookingContainerStatusSummary(anyList(), eq(requestId));
    }

    @Test
    public void testGetBookingContainerStatusSummariesWithEmptyIdList() {
        // Setup
        List<String> idList = Collections.emptyList();

        // Execute
        List<BookingContainerStatusSummary> result = dao.getBookingContainerStatusSummaries(idList, batchSize, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(mapper, never()).getBookingContainerStatusSummary(anyList(), eq(requestId));
    }

    @Test
    public void testGetBookingContainerStatusSummariesWithSmallBatchSize() {
        // Setup - 10 IDs with batch size of 3
        List<String> idList = Arrays.asList("ID1", "ID2", "ID3", "ID4", "ID5", "ID6", "ID7", "ID8", "ID9", "ID10");
        
        // Will be split into 4 batches: [3, 3, 3, 1]
        when(mapper.getBookingContainerStatusSummary(anyList(), eq(requestId)))
                .thenReturn(createMockSummaries(3))
                .thenReturn(createMockSummaries(3))
                .thenReturn(createMockSummaries(3))
                .thenReturn(createMockSummaries(1));

        // Execute
        List<BookingContainerStatusSummary> result = dao.getBookingContainerStatusSummaries(idList, 3, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should have 10 summaries (3+3+3+1)", Integer.valueOf(10), Integer.valueOf(result.size()));
        verify(mapper, times(4)).getBookingContainerStatusSummary(anyList(), eq(requestId));
    }

    @Test
    public void testGetBookingContainerStatusSummariesMapperReturnsEmpty() {
        // Setup
        List<String> idList = Arrays.asList("ID1", "ID2");
        when(mapper.getBookingContainerStatusSummary(anyList(), eq(requestId)))
                .thenReturn(Collections.emptyList());

        // Execute
        List<BookingContainerStatusSummary> result = dao.getBookingContainerStatusSummaries(idList, batchSize, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty when mapper returns empty", result.isEmpty());
        verify(mapper, times(1)).getBookingContainerStatusSummary(anyList(), eq(requestId));
    }

    @Test
    public void testGetBookingContainerStatusDetailsWithLargeDataSet() {
        // Setup - Test with 100 IDs and batch size 25 (4 batches)
        List<String> idList = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            idList.add("ID" + i);
        }

        when(mapper.getBookingContainerStatusDetail(anyList(), eq(requestId)))
                .thenReturn(createMockDetails(25))
                .thenReturn(createMockDetails(25))
                .thenReturn(createMockDetails(25))
                .thenReturn(createMockDetails(25));

        // Execute
        List<BookingContainerStatusDetail> result = dao.getBookingContainerStatusDetails(idList, batchSize, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should have 100 details", Integer.valueOf(100), Integer.valueOf(result.size()));
        verify(mapper, times(4)).getBookingContainerStatusDetail(anyList(), eq(requestId));
    }

    @Test
    public void testGetBookingContainerStatusSummariesWithLargeDataSet() {
        // Setup - Test with 100 IDs and batch size 25 (4 batches)
        List<String> idList = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            idList.add("ID" + i);
        }

        when(mapper.getBookingContainerStatusSummary(anyList(), eq(requestId)))
                .thenReturn(createMockSummaries(25))
                .thenReturn(createMockSummaries(25))
                .thenReturn(createMockSummaries(25))
                .thenReturn(createMockSummaries(25));

        // Execute
        List<BookingContainerStatusSummary> result = dao.getBookingContainerStatusSummaries(idList, batchSize, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should have 100 summaries", Integer.valueOf(100), Integer.valueOf(result.size()));
        verify(mapper, times(4)).getBookingContainerStatusSummary(anyList(), eq(requestId));
    }

    @Test
    public void testGetBookingContainerStatusDetailsWithBatchSizeOne() {
        // Setup - Test edge case with batch size 1
        List<String> idList = Arrays.asList("ID1", "ID2", "ID3");
        
        when(mapper.getBookingContainerStatusDetail(anyList(), eq(requestId)))
                .thenReturn(createMockDetails(1))
                .thenReturn(createMockDetails(1))
                .thenReturn(createMockDetails(1));

        // Execute
        List<BookingContainerStatusDetail> result = dao.getBookingContainerStatusDetails(idList, 1, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should have 3 details", Integer.valueOf(3), Integer.valueOf(result.size()));
        verify(mapper, times(3)).getBookingContainerStatusDetail(anyList(), eq(requestId));
    }

    @Test
    public void testGetBookingContainerStatusSummariesWithBatchSizeOne() {
        // Setup - Test edge case with batch size 1
        List<String> idList = Arrays.asList("ID1", "ID2", "ID3");
        
        when(mapper.getBookingContainerStatusSummary(anyList(), eq(requestId)))
                .thenReturn(createMockSummaries(1))
                .thenReturn(createMockSummaries(1))
                .thenReturn(createMockSummaries(1));

        // Execute
        List<BookingContainerStatusSummary> result = dao.getBookingContainerStatusSummaries(idList, 1, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should have 3 summaries", Integer.valueOf(3), Integer.valueOf(result.size()));
        verify(mapper, times(3)).getBookingContainerStatusSummary(anyList(), eq(requestId));
    }

    @Test
    public void testGetBookingContainerStatusDetailsWithSingleId() {
        // Setup - Test with single ID
        List<String> idList = Arrays.asList("ID1");
        List<BookingContainerStatusDetail> mockDetails = createMockDetails(1);
        
        when(mapper.getBookingContainerStatusDetail(anyList(), eq(requestId)))
                .thenReturn(mockDetails);

        // Execute
        List<BookingContainerStatusDetail> result = dao.getBookingContainerStatusDetails(idList, batchSize, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should have 1 detail", Integer.valueOf(1), Integer.valueOf(result.size()));
        verify(mapper, times(1)).getBookingContainerStatusDetail(anyList(), eq(requestId));
    }

    @Test
    public void testGetBookingContainerStatusSummariesWithSingleId() {
        // Setup - Test with single ID
        List<String> idList = Arrays.asList("ID1");
        List<BookingContainerStatusSummary> mockSummaries = createMockSummaries(1);
        
        when(mapper.getBookingContainerStatusSummary(anyList(), eq(requestId)))
                .thenReturn(mockSummaries);

        // Execute
        List<BookingContainerStatusSummary> result = dao.getBookingContainerStatusSummaries(idList, batchSize, requestId);

        // Verify
        assertNotNull("Result should not be null", result);
        assertEquals("Should have 1 summary", Integer.valueOf(1), Integer.valueOf(result.size()));
        verify(mapper, times(1)).getBookingContainerStatusSummary(anyList(), eq(requestId));
    }

    @Test
    public void testMapperInvocationOrderForDetails() {
        // Setup - Verify that batches are processed in order
        List<String> idList = Arrays.asList("ID1", "ID2", "ID3", "ID4", "ID5", "ID6");
        
        when(mapper.getBookingContainerStatusDetail(anyList(), eq(requestId)))
                .thenReturn(createMockDetails(3))
                .thenReturn(createMockDetails(3));

        // Execute
        dao.getBookingContainerStatusDetails(idList, 3, requestId);

        // Verify - Check that mapper was called twice in order
        verify(mapper, times(2)).getBookingContainerStatusDetail(idListCaptor.capture(), eq(requestId));
        
        List<List<String>> allBatches = idListCaptor.getAllValues();
        assertEquals("Should have 2 batches", Integer.valueOf(2), Integer.valueOf(allBatches.size()));
        assertEquals("First batch should have 3 IDs", Integer.valueOf(3), Integer.valueOf(allBatches.get(0).size()));
        assertEquals("Second batch should have 3 IDs", Integer.valueOf(3), Integer.valueOf(allBatches.get(1).size()));
    }

    @Test
    public void testMapperInvocationOrderForSummaries() {
        // Setup - Verify that batches are processed in order
        List<String> idList = Arrays.asList("ID1", "ID2", "ID3", "ID4", "ID5", "ID6");
        
        when(mapper.getBookingContainerStatusSummary(anyList(), eq(requestId)))
                .thenReturn(createMockSummaries(3))
                .thenReturn(createMockSummaries(3));

        // Execute
        dao.getBookingContainerStatusSummaries(idList, 3, requestId);

        // Verify - Check that mapper was called twice in order
        verify(mapper, times(2)).getBookingContainerStatusSummary(idListCaptor.capture(), eq(requestId));
        
        List<List<String>> allBatches = idListCaptor.getAllValues();
        assertEquals("Should have 2 batches", Integer.valueOf(2), Integer.valueOf(allBatches.size()));
        assertEquals("First batch should have 3 IDs", Integer.valueOf(3), Integer.valueOf(allBatches.get(0).size()));
        assertEquals("Second batch should have 3 IDs", Integer.valueOf(3), Integer.valueOf(allBatches.get(1).size()));
    }

    // Helper methods to create mock data

    private List<BookingContainerStatusDetail> createMockDetails(int count) {
        List<BookingContainerStatusDetail> details = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            details.add(BookingContainerStatusDetail.builder()
                    .carrierBookingNumber("CBN" + i)
                    .containerNumber("CONT" + i)
                    .eventDescription("Event " + i)
                    .build());
        }
        return details;
    }

    private List<BookingContainerStatusSummary> createMockSummaries(int count) {
        List<BookingContainerStatusSummary> summaries = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            summaries.add(BookingContainerStatusSummary.builder()
                    .carrierBookingNumber("CBN" + i)
                    .billOfLadingNumber("BL" + i)
                    .carrierName("Carrier " + i)
                    .build());
        }
        return summaries;
    }
}

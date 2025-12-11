package com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.persistance;

import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper.GeographyMapper;
import com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.model.AutoBookingReminderDetail;
import com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.persistance.mapper.AutoBookingReminderDetailsMapper;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class AutoBookingReminderDaoTest {

    @Mock
    private AutoBookingReminderDetailsMapper mapper;

    @Mock
    private GeographyMapper geographyMapper;

    @Mock
    private RequestParameters requestParameters;

    private AutoBookingReminderDao autoBookingReminderDao;
    
    private AutoCloseable closeable;

    @Before
    public void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        autoBookingReminderDao = new AutoBookingReminderDao(mapper, geographyMapper);
    }

    @After
    public void tearDown() throws Exception {
        closeable.close();
    }

    /**
     * Test case for: if(batchedFilterIdList != null && !batchedFilterIdList.isEmpty())
     * This test verifies that the condition is properly evaluated and getABRDetails is called
     * when the batched list is not null and not empty.
     */
    @Test
    public void testGetAutoBookingReminderDetail_BatchCondition_NotNullAndNotEmpty() {
        // Arrange
        List<LocationCode> locationCodeList = Arrays.asList(
                LocationCode.builder().unlocCode("NYC").build()
        );
        
        // Create a list that will result in non-null, non-empty batches
        List<String> filteredIdList = Arrays.asList("ID1", "ID2", "ID3");
        List<AutoBookingReminderDetail> mockDetails = Arrays.asList(
                new AutoBookingReminderDetail()
        );
        
        when(mapper.getABRFilteredIdList(requestParameters, locationCodeList)).thenReturn(filteredIdList);
        when(mapper.getABRDetails(any(List.class))).thenReturn(mockDetails);
        
        // Act
        List<AutoBookingReminderDetail> result = autoBookingReminderDao.getAutoBookingReminderDetail(
                requestParameters, locationCodeList, 2);
        
        // Assert - Verify that the condition passed and getABRDetails was called
        assertNotNull(result);
        // With batch size 2 and 3 items, we expect 2 batches: [ID1, ID2] and [ID3]
        verify(mapper, times(2)).getABRDetails(any(List.class));
    }

    /**
     * Test case for: if(batchedFilterIdList != null && !batchedFilterIdList.isEmpty())
     * This test verifies that when the condition fails (empty list), getABRDetails is NOT called.
     */
    @Test
    public void testGetAutoBookingReminderDetail_BatchCondition_EmptyList() {
        // Arrange
        List<LocationCode> locationCodeList = Arrays.asList(
                LocationCode.builder().unlocCode("NYC").build()
        );
        
        // Empty filtered list - condition should fail
        List<String> emptyFilteredIdList = Collections.emptyList();
        
        when(mapper.getABRFilteredIdList(requestParameters, locationCodeList)).thenReturn(emptyFilteredIdList);
        
        // Act
        List<AutoBookingReminderDetail> result = autoBookingReminderDao.getAutoBookingReminderDetail(
                requestParameters, locationCodeList, 2);
        
        // Assert - Verify that the condition failed and getABRDetails was never called
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, never()).getABRDetails(any(List.class));
    }

    /**
     * Test case for: if(batchedFilterIdList != null && !batchedFilterIdList.isEmpty())
     * This test verifies that when the filtered list is null, the production code throws NPE
     * due to Lists.partition() not handling null input.
     */
    @Test(expected = NullPointerException.class)
    public void testGetAutoBookingReminderDetail_BatchCondition_NullList() {
        // Arrange
        List<LocationCode> locationCodeList = Arrays.asList(
                LocationCode.builder().unlocCode("NYC").build()
        );
        
        // Null filtered list - this will cause NPE in Lists.partition()
        when(mapper.getABRFilteredIdList(requestParameters, locationCodeList)).thenReturn(null);
        
        // Act - This should throw NullPointerException due to production code bug
        autoBookingReminderDao.getAutoBookingReminderDetail(
                requestParameters, locationCodeList, 2);
    }

    /**
     * Test case for: return mapper.getBatchProcessedUptoDate();
     * This test verifies that the method properly delegates to the mapper and returns the result.
     */
    @Test
    public void testGetBatchProcessedUptoDate() {
        // Arrange
        String expectedDate = "2023-12-04 10:30:00";
        when(mapper.getBatchProcessedUptoDate()).thenReturn(expectedDate);
        
        // Act
        String result = autoBookingReminderDao.getBatchProcessedUptoDate();
        
        // Assert - Verify the return statement works correctly
        assertNotNull(result);
        assertEquals(expectedDate, result);
        verify(mapper, times(1)).getBatchProcessedUptoDate();
    }

    /**
     * Test case for: return mapper.getBatchProcessedUptoDate();
     * Edge case where mapper returns null.
     */
    @Test
    public void testGetBatchProcessedUptoDate_NullReturn() {
        // Arrange
        when(mapper.getBatchProcessedUptoDate()).thenReturn(null);
        
        // Act
        String result = autoBookingReminderDao.getBatchProcessedUptoDate();
        
        // Assert - Verify the return statement handles null correctly
        assertNull(result);
        verify(mapper, times(1)).getBatchProcessedUptoDate();
    }
}
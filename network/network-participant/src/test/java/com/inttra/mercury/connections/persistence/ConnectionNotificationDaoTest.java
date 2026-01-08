package com.inttra.mercury.connections.persistence;

import com.inttra.mercury.connections.persistence.mapper.ConnectionNotificationMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConnectionNotificationDaoTest {

    @Mock
    private ConnectionNotificationMapper mapper;

    @InjectMocks
    private ConnectionNotificationDao connectionNotificationDao;

    @Test
    void testUpdateConnectionRequestsForCarrierNotification() {
        String uniqueInstanceId = "test-instance-id";
        int maxTimesNotified = 3;
        int sendEmailAfterDays = 7;

        connectionNotificationDao.updateConnectionRequestsForCarrierNotification(uniqueInstanceId, maxTimesNotified, sendEmailAfterDays);

        verify(mapper, times(1)).updateConnectionRequestsForCarrierNotification(uniqueInstanceId, maxTimesNotified, sendEmailAfterDays);
    }

    @Test
    void testUpdateConnectionRequestsForCarrierNotification_withException() {
        String uniqueInstanceId = "test-instance-id";
        int maxTimesNotified = 3;
        int sendEmailAfterDays = 7;

        doThrow(new RuntimeException("Database error")).when(mapper)
                .updateConnectionRequestsForCarrierNotification(anyString(), anyInt(), anyInt());

        // Should not throw exception - logs error internally
        assertDoesNotThrow(() ->
                connectionNotificationDao.updateConnectionRequestsForCarrierNotification(uniqueInstanceId, maxTimesNotified, sendEmailAfterDays)
        );

        verify(mapper, times(1)).updateConnectionRequestsForCarrierNotification(uniqueInstanceId, maxTimesNotified, sendEmailAfterDays);
    }

    @Test
    void testGetConnectionRequestIdsForCarrierNotification() {
        String uniqueInstanceId = "test-instance-id";
        List<Integer> expectedIds = Arrays.asList(1, 2, 3, 4, 5);

        when(mapper.getConnectionRequestIdsForCarrierNotification(uniqueInstanceId)).thenReturn(expectedIds);

        List<Integer> result = connectionNotificationDao.getConnectionRequestIdsForCarrierNotification(uniqueInstanceId);

        assertEquals(expectedIds, result);
        assertEquals(5, result.size());
        verify(mapper, times(1)).getConnectionRequestIdsForCarrierNotification(uniqueInstanceId);
    }

    @Test
    void testGetConnectionRequestIdsForCarrierNotification_emptyList() {
        String uniqueInstanceId = "test-instance-id";
        List<Integer> emptyList = Arrays.asList();

        when(mapper.getConnectionRequestIdsForCarrierNotification(uniqueInstanceId)).thenReturn(emptyList);

        List<Integer> result = connectionNotificationDao.getConnectionRequestIdsForCarrierNotification(uniqueInstanceId);

        assertEquals(emptyList, result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getConnectionRequestIdsForCarrierNotification(uniqueInstanceId);
    }

    @Test
    void testUpdateConnectionRequestsAfterCarrierNotification() {
        int carrierConnectionRequestId = 123;
        int timesCarrierNotified = 2;

        connectionNotificationDao.updateConnectionRequestsAfterCarrierNotification(carrierConnectionRequestId, timesCarrierNotified);

        verify(mapper, times(1)).updateConnectionRequestsAfterCarrierNotification(carrierConnectionRequestId, timesCarrierNotified);
    }
}

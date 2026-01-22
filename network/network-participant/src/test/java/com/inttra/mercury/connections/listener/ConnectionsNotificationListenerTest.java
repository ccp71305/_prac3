package com.inttra.mercury.connections.listener;

import com.inttra.mercury.connections.model.ConnectionNotificationServiceConfig;
import com.inttra.mercury.connections.service.ConnectionNotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ConnectionsNotificationListenerTest {

    @Mock
    private ConnectionNotificationService connectionNotificationService;

    @Mock
    private ConnectionNotificationServiceConfig serviceConfig;

    private ConnectionsNotificationListener listener;

    @BeforeEach
    void setUp() {
        listener = new ConnectionsNotificationListener(connectionNotificationService, serviceConfig);
    }

    @Test
    void testConstructor() {
        assertNotNull(listener);
    }

    @Test
    void testStartup_withConfiguredBatchSize() {
        int batchSize = 5;
        when(serviceConfig.getNumberOfBatchesToPoll()).thenReturn(batchSize);
        when(connectionNotificationService.getConnectionRequestIdsForCarrierNotification())
                .thenReturn(Collections.emptyList());

        listener.startup();

        verify(connectionNotificationService, times(1)).updateConnectionRequestsForCarrierNotification();
        verify(connectionNotificationService, times(1)).getConnectionRequestIdsForCarrierNotification();
    }

    @Test
    void testStartup_withDefaultBatchSize_nullConfig() {
        listener = new ConnectionsNotificationListener(connectionNotificationService, null);
        when(connectionNotificationService.getConnectionRequestIdsForCarrierNotification())
                .thenReturn(Collections.emptyList());

        listener.startup();

        // Should use default batch size of 10
        verify(connectionNotificationService, times(1)).updateConnectionRequestsForCarrierNotification();
        verify(connectionNotificationService, times(1)).getConnectionRequestIdsForCarrierNotification();
    }

    @Test
    void testStartup_withDefaultBatchSize_nullNumberOfBatches() {
        when(serviceConfig.getNumberOfBatchesToPoll()).thenReturn(null);
        when(connectionNotificationService.getConnectionRequestIdsForCarrierNotification())
                .thenReturn(Collections.emptyList());

        listener.startup();

        verify(connectionNotificationService, times(1)).updateConnectionRequestsForCarrierNotification();
        verify(connectionNotificationService, times(1)).getConnectionRequestIdsForCarrierNotification();
    }

    @Test
    void testStartup_withZeroBatchSize() {
        when(serviceConfig.getNumberOfBatchesToPoll()).thenReturn(0);
        when(connectionNotificationService.getConnectionRequestIdsForCarrierNotification())
                .thenReturn(Collections.emptyList());

        listener.startup();

        // Should use default batch size of 10
        verify(connectionNotificationService, times(1)).updateConnectionRequestsForCarrierNotification();
    }

    @Test
    void testStartup_withNegativeBatchSize() {
        when(serviceConfig.getNumberOfBatchesToPoll()).thenReturn(-5);
        when(connectionNotificationService.getConnectionRequestIdsForCarrierNotification())
                .thenReturn(Collections.emptyList());

        listener.startup();

        // Should use default batch size of 10
        verify(connectionNotificationService, times(1)).updateConnectionRequestsForCarrierNotification();
    }

    @Test
    void testStartup_processesMultipleBatches() {
        int batchSize = 3;
        when(serviceConfig.getNumberOfBatchesToPoll()).thenReturn(batchSize);
        when(connectionNotificationService.getConnectionRequestIdsForCarrierNotification())
                .thenReturn(Arrays.asList(1, 2, 3))  // First batch has results
                .thenReturn(Arrays.asList(4, 5))     // Second batch has results
                .thenReturn(Collections.emptyList()); // Third batch empty, stops

        listener.startup();

        verify(connectionNotificationService, times(3)).updateConnectionRequestsForCarrierNotification();
        verify(connectionNotificationService, times(3)).getConnectionRequestIdsForCarrierNotification();
        verify(connectionNotificationService, times(5)).sendRemainderNotificationForCarrier(anyInt());
    }

    @Test
    void testStartup_sendsNotificationsForEachRequest() {
        int batchSize = 2;
        when(serviceConfig.getNumberOfBatchesToPoll()).thenReturn(batchSize);
        when(connectionNotificationService.getConnectionRequestIdsForCarrierNotification())
                .thenReturn(Arrays.asList(100, 200, 300))
                .thenReturn(Collections.emptyList());

        listener.startup();

        verify(connectionNotificationService, times(1)).sendRemainderNotificationForCarrier(100);
        verify(connectionNotificationService, times(1)).sendRemainderNotificationForCarrier(200);
        verify(connectionNotificationService, times(1)).sendRemainderNotificationForCarrier(300);
    }

    @Test
    void testStartup_stopsWhenNoResults() {
        int batchSize = 5;
        when(serviceConfig.getNumberOfBatchesToPoll()).thenReturn(batchSize);
        when(connectionNotificationService.getConnectionRequestIdsForCarrierNotification())
                .thenReturn(Arrays.asList(1, 2))
                .thenReturn(Collections.emptyList());

        listener.startup();

        // Should stop after second batch since it returned empty
        verify(connectionNotificationService, times(2)).updateConnectionRequestsForCarrierNotification();
        verify(connectionNotificationService, times(2)).getConnectionRequestIdsForCarrierNotification();
    }

    @Test
    void testStartup_handlesNullConnectionRequestIds() {
        int batchSize = 2;
        when(serviceConfig.getNumberOfBatchesToPoll()).thenReturn(batchSize);
        when(connectionNotificationService.getConnectionRequestIdsForCarrierNotification())
                .thenReturn(null)
                .thenReturn(Collections.emptyList());

        listener.startup();

        // Should handle null gracefully and not call sendRemainderNotificationForCarrier
        verify(connectionNotificationService, times(2)).updateConnectionRequestsForCarrierNotification();
        verify(connectionNotificationService, times(2)).getConnectionRequestIdsForCarrierNotification();
        verify(connectionNotificationService, never()).sendRemainderNotificationForCarrier(anyInt());
    }

    @Test
    void testStartup_handlesExceptionInUpdate() {
        int batchSize = 2;
        when(serviceConfig.getNumberOfBatchesToPoll()).thenReturn(batchSize);
        doThrow(new RuntimeException("Update failed"))
                .doNothing()
                .when(connectionNotificationService).updateConnectionRequestsForCarrierNotification();
        when(connectionNotificationService.getConnectionRequestIdsForCarrierNotification())
                .thenReturn(Collections.emptyList());

        listener.startup();

        // Should handle exception and continue to next batch
        verify(connectionNotificationService, times(2)).updateConnectionRequestsForCarrierNotification();
    }

    @Test
    void testStartup_handlesExceptionInGetIds() {
        int batchSize = 2;
        when(serviceConfig.getNumberOfBatchesToPoll()).thenReturn(batchSize);
        when(connectionNotificationService.getConnectionRequestIdsForCarrierNotification())
                .thenThrow(new RuntimeException("Get failed"))
                .thenReturn(Collections.emptyList());

        listener.startup();

        // Should handle exception and continue to next batch
        verify(connectionNotificationService, times(2)).updateConnectionRequestsForCarrierNotification();
    }

    @Test
    void testStartup_handlesExceptionInSendNotification() {
        int batchSize = 2;
        when(serviceConfig.getNumberOfBatchesToPoll()).thenReturn(batchSize);
        when(connectionNotificationService.getConnectionRequestIdsForCarrierNotification())
                .thenReturn(Arrays.asList(1, 2))
                .thenReturn(Collections.emptyList());
        // First call throws exception - forEach will stop and outer catch handles it
        doThrow(new RuntimeException("Send failed")).when(connectionNotificationService).sendRemainderNotificationForCarrier(1);

        // Should not throw exception - it's caught and logged
        assertDoesNotThrow(() -> listener.startup());

        // Only first call is attempted before exception
        verify(connectionNotificationService, times(1)).sendRemainderNotificationForCarrier(1);
        // Second call never happens because forEach stops on exception
        verify(connectionNotificationService, never()).sendRemainderNotificationForCarrier(2);
    }

    @Test
    void testStartup_exceptionInStartup() {
        when(serviceConfig.getNumberOfBatchesToPoll()).thenThrow(new RuntimeException("Config error"));

        // Should catch exception and not propagate
        assertDoesNotThrow(() -> listener.startup());
    }

    @Test
    void testShutdown() {
        listener.shutdown();

        // Verify shutdown sets interrupted flag - next startup should not process
        listener.startup();

        verify(connectionNotificationService, never()).updateConnectionRequestsForCarrierNotification();
    }

    @Test
    void testStartup_afterThreadInterrupt() {
        Thread.currentThread().interrupt();

        listener.startup();

        verify(connectionNotificationService, never()).updateConnectionRequestsForCarrierNotification();

        // Clear interrupt flag
        Thread.interrupted();
    }

    @Test
    void testShutdown_thenStartup() {
        // First startup should work
        when(serviceConfig.getNumberOfBatchesToPoll()).thenReturn(1);
        when(connectionNotificationService.getConnectionRequestIdsForCarrierNotification())
                .thenReturn(Collections.emptyList());
        
        listener.startup();
        verify(connectionNotificationService, times(1)).updateConnectionRequestsForCarrierNotification();

        // Shutdown
        listener.shutdown();

        // Second startup should be blocked
        reset(connectionNotificationService);
        listener.startup();
        verify(connectionNotificationService, never()).updateConnectionRequestsForCarrierNotification();
    }

    @Test
    void testStartup_multipleBatchesUntilLimit() {
        int batchSize = 3;
        when(serviceConfig.getNumberOfBatchesToPoll()).thenReturn(batchSize);
        // Return results for all 3 batches - should stop at batch limit even if results exist
        when(connectionNotificationService.getConnectionRequestIdsForCarrierNotification())
                .thenReturn(Arrays.asList(1))
                .thenReturn(Arrays.asList(2))
                .thenReturn(Arrays.asList(3));

        listener.startup();

        // Should process exactly 3 batches and stop
        verify(connectionNotificationService, times(3)).updateConnectionRequestsForCarrierNotification();
        verify(connectionNotificationService, times(3)).getConnectionRequestIdsForCarrierNotification();
        verify(connectionNotificationService, times(3)).sendRemainderNotificationForCarrier(anyInt());
    }
}

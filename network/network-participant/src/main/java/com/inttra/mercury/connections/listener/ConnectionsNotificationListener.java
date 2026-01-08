package com.inttra.mercury.connections.listener;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connections.model.ConnectionNotificationServiceConfig;
import com.inttra.mercury.connections.service.ConnectionNotificationService;
import com.inttra.mercury.listener.Listener;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Singleton
public class ConnectionsNotificationListener implements Listener {

    private final ConnectionNotificationService connectionNotificationService;
    private volatile boolean interrupted = false;
    private ConnectionNotificationServiceConfig serviceConfig;
    private final int DEFAULT_MAX_BATCH_SIZE = 10;

    @Inject
    public ConnectionsNotificationListener(ConnectionNotificationService connectionNotificationService, ConnectionNotificationServiceConfig serviceConfig) {
        this.connectionNotificationService = connectionNotificationService;
        this.serviceConfig = serviceConfig;
    }

    /**
     * Start the listener
     * This listener when invoked will poll network database for carrier connection notifications.
     */
    @Override
    public void startup() {
        log.info("Connection Notification Listener Started");
        try {
            int batchSize = (serviceConfig != null &&
                             serviceConfig.getNumberOfBatchesToPoll() != null  &&
                             serviceConfig.getNumberOfBatchesToPoll() > 0) ? serviceConfig.getNumberOfBatchesToPoll() : DEFAULT_MAX_BATCH_SIZE;
            if (!isStop()) {
                processConnectionNotifications(batchSize);
            }
        }
        catch (Exception ex) {
            log.error("Exception in " + getClass().getName() + " Listener :", ex);
        }
    }

    /**
     * Shutdown the listener
     */
    @Override
    public void shutdown() {
        interrupted = true;
    }

    private boolean isStop() {
        return Thread.currentThread().isInterrupted() || interrupted;
    }

    private void processConnectionNotifications(int batchSize) {
        processNotificationServiceForCarriers(batchSize);
    }

    /**
     *  Notification service performs in 3 steps.
     *  1. Identify the transactions for Notifications (Update such transactions with unique instance id - Separate for each task)
     *  2. Fetch identified transaction from above.
     *  3. Send reminder for transaction and update the fields respectively.
     */
    private void processNotificationServiceForCarriers(int batchSize) {
        // Identify and update the requests with the Unique Notification ID
        boolean nextRun = true;
        for (int batchIndex = 0; (batchIndex < batchSize && nextRun); batchIndex++) {
            try {
                connectionNotificationService.updateConnectionRequestsForCarrierNotification();
                List<Integer> carrierConnectionsRequestIdList = connectionNotificationService.getConnectionRequestIdsForCarrierNotification();
                if(carrierConnectionsRequestIdList != null && !carrierConnectionsRequestIdList.isEmpty()) {
                    carrierConnectionsRequestIdList.forEach(connectionRequestId -> connectionNotificationService.sendRemainderNotificationForCarrier(connectionRequestId));
                }
                nextRun = carrierConnectionsRequestIdList.size() > 0; // Execute the next cycle if the records were found in the current cycle.
            }
            catch (Exception ex) {
                log.error("Error while processing connection notification: ", ex);
            }
        }
    }
}

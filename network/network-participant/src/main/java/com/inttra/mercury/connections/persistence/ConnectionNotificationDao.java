package com.inttra.mercury.connections.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.connections.persistence.mapper.ConnectionNotificationMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class ConnectionNotificationDao {

    private ConnectionNotificationMapper mapper;

    @Inject
    public ConnectionNotificationDao(ConnectionNotificationMapper mapper) {
        this.mapper = mapper;
    }

    public void updateConnectionRequestsForCarrierNotification(String uniqueInstanceId, int maxTimesNotified, int sendEmailAfterDays) {
        try {
            mapper.updateConnectionRequestsForCarrierNotification(uniqueInstanceId, maxTimesNotified, sendEmailAfterDays);
        }
        catch (Exception ex) {
            log.error("Error while updating the connection request for reminder notification.", ex);
        }
    }

    public List<Integer> getConnectionRequestIdsForCarrierNotification(String uniqueInstanceId) {
        return mapper.getConnectionRequestIdsForCarrierNotification(uniqueInstanceId);
    }

    public void updateConnectionRequestsAfterCarrierNotification(int carrierConnectionRequestId, int timesCarrierNotified) {
        mapper.updateConnectionRequestsAfterCarrierNotification(carrierConnectionRequestId, timesCarrierNotified);
    }
}

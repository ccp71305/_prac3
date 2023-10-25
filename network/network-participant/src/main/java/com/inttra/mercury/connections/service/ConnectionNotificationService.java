package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.persistence.ConnectionNotificationDao;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Named;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class ConnectionNotificationService {

    private ConnectionNotificationDao notificationDao;
    private String uniqueInstanceId;
    private CarrierConnectionReadService carrierConnectionService;
    private ConnectionRulesReadService connectionRulesService;
    private EmailSender emailSender;

    // Send remainder email after 5th and 12th day after the status date.
    private final Map<Integer, Integer> CARRIER_REMAINDER_NOTIFICATIONS_AFTER_DAYS_MAP = new HashMap<>();

    @Inject
    public ConnectionNotificationService(@Named("UniqueInstanceId") String uniqueInstanceId,
                                         ConnectionNotificationDao notificationDao,
                                         CarrierConnectionReadService carrierConnectionService,
                                         ConnectionRulesReadService connectionRulesService,
                                         EmailSender emailSender) {
        this.notificationDao = notificationDao;
        this.uniqueInstanceId = uniqueInstanceId;
        this.carrierConnectionService = carrierConnectionService;
        this.connectionRulesService = connectionRulesService;
        this.emailSender = emailSender;

        CARRIER_REMAINDER_NOTIFICATIONS_AFTER_DAYS_MAP.put(1, 5); // send first reminder email after 5 days
        CARRIER_REMAINDER_NOTIFICATIONS_AFTER_DAYS_MAP.put(2, 12); // send second reminder email after 12 days
    }

    /**
     * This method execute updates based on the CARRIER_REMAINDER_NOTIFICATIONS_AFTER_DAYS_MAP
     *  For Eg: 1, 5 -> indicates , It would send the reminder email if timesCarrierNotified < 1 and LastModified is at least 5 days old.
     */
    public void updateConnectionRequestsForCarrierNotification(){
        CARRIER_REMAINDER_NOTIFICATIONS_AFTER_DAYS_MAP.entrySet().forEach(sendEmailAfterDays -> {
            notificationDao.updateConnectionRequestsForCarrierNotification(uniqueInstanceId, sendEmailAfterDays.getKey(), sendEmailAfterDays.getValue());
        });
    }

    /**
     * Fetch the transactions that was updated by the instance earlier.
     * @return
     */
    public List<Integer> getConnectionRequestIdsForCarrierNotification() {
        return notificationDao.getConnectionRequestIdsForCarrierNotification(uniqueInstanceId);
    }

    /**
     * Send remainder Notification.
     * @param carrierConnectionRequestId
     */
    public void sendRemainderNotificationForCarrier(int carrierConnectionRequestId) {
        CarrierConnectionRequest carrierConnectionRequest = carrierConnectionService.getCarrierConnectionRequestById(carrierConnectionRequestId);
        boolean emailSent = false;
        int timesCarrierNotified = carrierConnectionRequest.getTimesCarrierNotified() == null ? 0 : carrierConnectionRequest.getTimesCarrierNotified();
        if (!Strings.isNullOrEmpty(carrierConnectionRequest.getConnectionRuleId()) && timesCarrierNotified < CARRIER_REMAINDER_NOTIFICATIONS_AFTER_DAYS_MAP.size()) {
            Optional<ConnectionRule> matchedConnectionRule = connectionRulesService.getConnectionRuleById(carrierConnectionRequest.getConnectionRuleId());
            if(matchedConnectionRule.isPresent()) {
                if(matchedConnectionRule.get().isActive() && matchedConnectionRule.get().isSendNotificationForNewRequests()) {
                    emailSent = emailSender.sendConnectionRequestCarrierReminderEmail(carrierConnectionRequest, matchedConnectionRule.get().getNotificationEmailAddresses());
                }
            }
            else {
                log.warn(String.format("Connection Rule with id %s is not found. Please remove rule id from connection requests %s", carrierConnectionRequest.getConnectionRuleId(), carrierConnectionRequest.getId()));
            }
        }
        timesCarrierNotified = emailSent ? timesCarrierNotified + 1 : timesCarrierNotified; // increment only if the email is sent successfully.
        notificationDao.updateConnectionRequestsAfterCarrierNotification(carrierConnectionRequestId, timesCarrierNotified);
    }
}

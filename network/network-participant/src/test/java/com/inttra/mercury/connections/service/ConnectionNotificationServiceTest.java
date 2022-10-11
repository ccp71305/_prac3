package com.inttra.mercury.connections.service;

import com.inttra.mercury.connections.model.carrierconnections.CarrierConnectionRequest;
import com.inttra.mercury.connections.model.connectionrules.ConnectionRule;
import com.inttra.mercury.connections.persistence.ConnectionNotificationDao;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class ConnectionNotificationServiceTest {

    private ConnectionNotificationDao connectionNotificationDao;
    private String uniqueInstanceId;
    private CarrierConnectionReadService carrierConnectionService;
    private ConnectionRulesReadService connectionRulesService;
    private EmailSender emailSender;
    private ConnectionNotificationService connectionNotificationService;


    @Before
    public void setUp() throws Exception {
        connectionNotificationDao = mock(ConnectionNotificationDao.class);
        uniqueInstanceId = UUID.randomUUID().toString();
        carrierConnectionService = mock(CarrierConnectionService.class);
        connectionRulesService = mock((ConnectionRulesService.class));
        emailSender = mock(EmailSender.class);
        connectionNotificationService = new ConnectionNotificationService(uniqueInstanceId, connectionNotificationDao, carrierConnectionService, connectionRulesService, emailSender);
    }

    @Test
    public void sendRemainderNotificationForCarrier() {

        int carrierConnectionRequestId = 29;
        CarrierConnectionRequest request = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequestemail.json", CarrierConnectionRequest.class);
        request.setConnectionRuleId("d7e570c5-cacd-4668-a6e4-86a2864f2e19");
        ConnectionRule connectionRule = ResourceHelper.getJsonResource("connections/connectionrules/sampleconnectionrule.json", ConnectionRule.class);
        when(carrierConnectionService.getCarrierConnectionRequestById(eq(carrierConnectionRequestId))).thenReturn(request);
        when(connectionRulesService.getConnectionRuleById(eq("d7e570c5-cacd-4668-a6e4-86a2864f2e19"))).thenReturn(Optional.of(connectionRule));
        when(emailSender.sendConnectionRequestCarrierReminderEmail(any(CarrierConnectionRequest.class), anyList())).thenReturn(true);
        connectionNotificationService.sendRemainderNotificationForCarrier(29);

        verify(carrierConnectionService, times(1)).getCarrierConnectionRequestById(eq(29));
        verify(connectionRulesService, times(1)).getConnectionRuleById(eq("d7e570c5-cacd-4668-a6e4-86a2864f2e19"));
        verify(emailSender, times(1)).sendConnectionRequestCarrierReminderEmail(any(CarrierConnectionRequest.class), anyList());
        verify(connectionNotificationDao, times(1)).updateConnectionRequestsAfterCarrierNotification(29, 1);
        verifyNoMoreInteractions(carrierConnectionService, connectionRulesService, emailSender, connectionNotificationDao);
    }

    @Test
    public void sendRemainderNotificationForCarrier_MaxTimesNotified() {

        int carrierConnectionRequestId = 29;
        CarrierConnectionRequest request = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequestemail.json", CarrierConnectionRequest.class);
        request.setConnectionRuleId("d7e570c5-cacd-4668-a6e4-86a2864f2e19");
        request.setTimesCarrierNotified(2);
        ConnectionRule connectionRule = ResourceHelper.getJsonResource("connections/connectionrules/sampleconnectionrule.json", ConnectionRule.class);
        when(carrierConnectionService.getCarrierConnectionRequestById(eq(carrierConnectionRequestId))).thenReturn(request);
        connectionNotificationService.sendRemainderNotificationForCarrier(29);

        verify(carrierConnectionService, times(1)).getCarrierConnectionRequestById(eq(29));
        verify(connectionNotificationDao, times(1)).updateConnectionRequestsAfterCarrierNotification(29, 2);
        verifyNoMoreInteractions(carrierConnectionService, connectionRulesService, emailSender, connectionNotificationDao);
    }

    @Test
    public void sendRemainderNotificationForCarrierRuleDeletedOrInActive() {
        int carrierConnectionRequestId = 29;
        CarrierConnectionRequest request = ResourceHelper.getJsonResource("connections/carrierconnections/carrierconnectionrequestemail.json", CarrierConnectionRequest.class);
        request.setConnectionRuleId("d7e570c5-cacd-4668-a6e4-86a2864f2e19");
        when(carrierConnectionService.getCarrierConnectionRequestById(eq(carrierConnectionRequestId))).thenReturn(request);
        when(connectionRulesService.getConnectionRuleById(eq("d7e570c5-cacd-4668-a6e4-86a2864f2e19"))).thenReturn(Optional.empty());
        connectionNotificationService.sendRemainderNotificationForCarrier(29);

        verify(carrierConnectionService, times(1)).getCarrierConnectionRequestById(eq(29));
        verify(connectionRulesService, times(1)).getConnectionRuleById(eq("d7e570c5-cacd-4668-a6e4-86a2864f2e19"));
        verify(connectionNotificationDao, times(1)).updateConnectionRequestsAfterCarrierNotification(29, 0);
        verifyNoMoreInteractions(carrierConnectionService, connectionRulesService, emailSender, connectionNotificationDao);
    }
}